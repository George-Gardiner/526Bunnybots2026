"""Instinct Chat for Windows (also runs on Mac/Linux).

Chats with Instinct through a Gmail mailbox. No SMS, no phone needed.
Your message is emailed to the Instinct mailbox, Instinct replies by email,
and this window shows the reply. Standard library only.

It can also run commands Instinct sends (to test and debug things):
  - Commands arrive as email with subject "instinctchat: cmd <id>".
  - Only mail this mailbox sent to itself is accepted (From this mailbox
    and in Sent). Anything else is ignored.
  - Read-only commands and scripts/tests inside this folder run at once.
  - Anything that deletes files, installs software, touches paths outside
    this folder, or uses the network waits for you to click Approve.
  - Results go back as email with subject "instinctchat: out <id>".

Setup: see README.md (needs a Gmail app password, kept only on this PC).
"""
import email
import imaplib
import json
import ntpath
import os
import posixpath
import queue
import re
import smtplib
import ssl
import subprocess
import threading
import time
import tkinter as tk
import uuid
from email.header import decode_header, make_header
from email.message import EmailMessage
from tkinter import messagebox, scrolledtext, simpledialog

MAILBOX = os.environ.get("INSTINCT_MAILBOX", "notmclovin402@gmail.com")
SEND_PREFIX = "instinctchat: you"
REPLY_PREFIX = "instinctchat: reply"
CMD_PREFIX = "instinctchat: cmd"
OUT_PREFIX = "instinctchat: out"
POLL_SECONDS = 4
APP_DIR = os.path.dirname(os.path.abspath(__file__))
CMD_TIMEOUT = 60        # seconds before a command is killed
OUT_LIMIT = 20000       # max characters of output mailed back
CONFIG_DIR = os.path.join(os.environ.get("APPDATA") or os.path.expanduser("~"), "instinct-chat")
CONFIG_FILE = os.path.join(CONFIG_DIR, "config.json")

# Anything matching one of these waits for a click in the window.
RISKY = [
    (r"\b(del|erase|rm|rmdir|rd|ri)\b|remove-item", "deletes files"),
    (r"\b(pip3?|npm|yarn|pnpm|winget|choco|chocolatey|msiexec|apt|apt-get)\b", "installs software"),
    (r"\b(curl|wget|iwr|irm|nc|ncat|ssh|scp|ftp|telnet|netsh|bitsadmin)\b"
     r"|invoke-webrequest|invoke-restmethod", "uses the network"),
    (r"\b(format|diskpart|shutdown|reg|regedit|schtasks|taskkill|wmic|rundll32|sc|takeown|icacls|attrib)\b",
     "changes the system"),
    (r"(^|\s)\.\.(\s|$)|\.\.[\\/]", "points outside this folder"),
    (r"(^|\s)~", "points outside this folder"),
]
PATH_TOKEN = re.compile(r"[a-zA-Z]:[\\/][^\s\"'<>|;&]*|\\\\[^\s\"'<>|;&]+|(?<!\w)/[^\s\"'<>|;&]+")


def load_password():
    pw = os.environ.get("INSTINCT_APP_PASSWORD")
    if pw:
        return pw.replace(" ", "")
    try:
        with open(CONFIG_FILE, encoding="utf-8") as f:
            return json.load(f).get("app_password", "").replace(" ", "")
    except (OSError, ValueError):
        return ""


def save_password(pw):
    os.makedirs(CONFIG_DIR, exist_ok=True)
    with open(CONFIG_FILE, "w", encoding="utf-8") as f:
        json.dump({"app_password": pw}, f)


def decode(value):
    return str(make_header(decode_header(value or "")))


def body_text(msg):
    if msg.is_multipart():
        for part in msg.walk():
            if part.get_content_type() == "text/plain" and not part.get_filename():
                return part.get_payload(decode=True).decode(part.get_content_charset() or "utf-8", "replace")
        return ""
    payload = msg.get_payload(decode=True) or b""
    return payload.decode(msg.get_content_charset() or "utf-8", "replace")


def clean_reply(text):
    out = []
    for line in text.splitlines():
        if line.startswith(">") or (line.startswith("On ") and line.rstrip().endswith("wrote:")):
            break
        out.append(line)
    return "\n".join(out).strip()


def classify(command):
    """Return (mode, reason): mode is 'auto' or 'approval'."""
    low = command.lower()
    for pattern, reason in RISKY:
        if re.search(pattern, low):
            return "approval", reason
    for token in PATH_TOKEN.findall(command):
        if os.name == "nt" and token.startswith("/") and not token.startswith("//"):
            continue  # a /flag, not a path, on Windows
        if not path_inside_app(token.strip("\"'")):
            return "approval", "path outside this folder: %s" % token
    return "auto", ""


def path_inside_app(path):
    """True if the path resolves inside APP_DIR, on either Windows or posix rules."""
    if re.match(r"^[a-zA-Z]:", path) or path.startswith(("\\\\", "//")):
        mod = ntpath
    elif path.startswith("/"):
        mod = posixpath
    else:
        mod = os.path
    full = path if mod.isabs(path) else mod.join(APP_DIR, path)
    norm = mod.normpath(full)
    app = mod.normpath(APP_DIR)
    return norm == app or norm.startswith(app + mod.sep)


def run_shell(command):
    """Run the command in APP_DIR. Return (status, output)."""
    if os.name == "nt":
        argv = ["cmd", "/c", command.replace("\r\n", " & ").replace("\n", " & ")]
    else:
        argv = ["/bin/sh", "-c", command]
    proc = subprocess.Popen(
        argv, cwd=APP_DIR, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        text=True, errors="replace")
    try:
        out, _ = proc.communicate(timeout=CMD_TIMEOUT)
        status = "ok exit=%s" % proc.returncode
    except subprocess.TimeoutExpired:
        if os.name == "nt":
            subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)],
                           capture_output=True)
        else:
            proc.kill()
        out, _ = proc.communicate()
        status = "timeout after %ds (killed)" % CMD_TIMEOUT
    out = (out or "").strip()
    if len(out) > OUT_LIMIT:
        out = out[:OUT_LIMIT] + "\n... [truncated at %d characters]" % OUT_LIMIT
    return status, out


class Chat:
    def __init__(self, root, password):
        self.root = root
        self.password = password
        self.events = queue.Queue()
        self.seen = set()
        self.last_uid = None
        self.stop = False
        self.need_pw = False
        self.asking = False
        root.title("Instinct Chat")
        root.geometry("520x560")
        self.log = scrolledtext.ScrolledText(root, wrap="word", state="disabled", font=("Segoe UI", 10))
        self.log.pack(fill="both", expand=True, padx=8, pady=(8, 4))
        self.log.tag_config("you", foreground="#1a56db")
        self.log.tag_config("bot", foreground="#0e7a3b")
        self.log.tag_config("cmd", foreground="#8a4baf")
        self.log.tag_config("sys", foreground="#777777")
        row = tk.Frame(root)
        row.pack(fill="x", padx=8, pady=(0, 8))
        self.entry = tk.Text(row, height=3, wrap="word", font=("Segoe UI", 10))
        self.entry.pack(side="left", fill="x", expand=True)
        self.entry.bind("<Return>", self.on_enter)
        self.btn = tk.Button(row, text="Send", width=8, command=self.send)
        self.btn.pack(side="left", padx=(6, 0), fill="y")
        self.pw_btn = tk.Button(root, text="Change password", command=lambda: self.ask_password(False))
        self.pw_btn.pack(anchor="e", padx=8)
        self.status = tk.Label(root, text="Connecting...", anchor="w", fg="#777777")
        self.status.pack(fill="x", padx=8)
        self.add("sys", "Messages go to Instinct by email. Replies usually take a few seconds to a minute.")
        self.add("sys", "Commands from Instinct run in %s. Safe ones run at once; risky ones wait for your approval." % APP_DIR)
        threading.Thread(target=self.poll_loop, daemon=True).start()
        root.after(200, self.drain)
        root.protocol("WM_DELETE_WINDOW", self.close)

    def close(self):
        self.stop = True
        self.root.destroy()

    def add(self, tag, text):
        self.log.config(state="normal")
        label = {"you": "You: ", "bot": "Instinct: ", "cmd": "", "sys": ""}[tag]
        self.log.insert("end", label + text + "\n\n", tag)
        self.log.config(state="disabled")
        self.log.see("end")

    def on_enter(self, event):
        if event.state & 0x1:  # Shift+Enter inserts a newline
            return None
        self.send()
        return "break"

    def send(self):
        text = self.entry.get("1.0", "end").strip()
        if not text:
            return
        self.entry.delete("1.0", "end")
        self.add("you", text)
        threading.Thread(target=self.send_mail, args=(SEND_PREFIX, text), daemon=True).start()

    def send_mail(self, prefix, text):
        msg = EmailMessage()
        msg["From"] = MAILBOX
        msg["To"] = MAILBOX
        msg["Subject"] = "%s %s" % (prefix, uuid.uuid4().hex[:8])
        msg.set_content(text)
        try:
            with smtplib.SMTP_SSL("smtp.gmail.com", 465, context=ssl.create_default_context(), timeout=30) as s:
                s.login(MAILBOX, self.password)
                s.send_message(msg)
            self.events.put(("status", "Sent. Waiting for Instinct..."))
        except smtplib.SMTPAuthenticationError:
            self.events.put(("auth", "Gmail rejected the app password."))
        except Exception as exc:  # noqa: BLE001
            self.events.put(("sys", "Could not send: %s" % exc))

    def send_result(self, cid, status, output):
        body = "STATUS: %s\n\n%s" % (status, output or "(no output)")
        msg = EmailMessage()
        msg["From"] = MAILBOX
        msg["To"] = MAILBOX
        msg["Subject"] = "%s %s" % (OUT_PREFIX, cid)
        msg.set_content(body)
        try:
            with smtplib.SMTP_SSL("smtp.gmail.com", 465, context=ssl.create_default_context(), timeout=30) as s:
                s.login(MAILBOX, self.password)
                s.send_message(msg)
        except Exception as exc:  # noqa: BLE001
            self.events.put(("sys", "Could not mail result for %s: %s" % (cid, exc)))

    def run_command(self, cid, command):
        try:
            status, out = run_shell(command)
        except Exception as exc:  # noqa: BLE001
            status, out = "error: %s" % exc, ""
        self.send_result(cid, status, out)
        preview = out if len(out) <= 300 else out[:300] + " ..."
        self.events.put(("cmd", "[cmd %s] done: %s\n%s" % (cid, status, preview)))
        self.events.put(("status", "Connected as %s" % MAILBOX))

    def handle_command(self, cid, command):
        if not command:
            self.add("sys", "[cmd %s] empty command, ignored." % cid)
            return
        mode, reason = classify(command)
        if mode == "auto":
            self.add("cmd", "[cmd %s] running automatically: %s" % (cid, command))
            threading.Thread(target=self.run_command, args=(cid, command), daemon=True).start()
            return
        self.add("cmd", "[cmd %s] needs your approval (%s): %s" % (cid, reason, command))
        ok = messagebox.askyesno(
            "Approve command?",
            "Instinct wants to run this on your PC (flagged: %s):\n\n%s\n\nRun it?" % (reason, command),
            parent=self.root)
        if ok:
            self.add("cmd", "[cmd %s] approved by you, running." % cid)
            threading.Thread(target=self.run_command, args=(cid, command), daemon=True).start()
        else:
            self.add("cmd", "[cmd %s] denied by you." % cid)
            threading.Thread(target=self.send_result, args=(cid, "denied by user", ""), daemon=True).start()

    def poll_loop(self):
        imap = None
        while not self.stop:
            try:
                if imap is None:
                    imap = imaplib.IMAP4_SSL("imap.gmail.com", timeout=30)
                    imap.login(MAILBOX, self.password)
                    self.events.put(("status", "Connected as %s" % MAILBOX))
                self.poll_once(imap)
            except imaplib.IMAP4.error as exc:
                imap = None
                if "AUTHENTICATIONFAILED" in str(exc).upper() or "invalid credentials" in str(exc).lower():
                    self.need_pw = True
                    self.events.put(("auth", "Gmail rejected the app password."))
                    while self.need_pw and not self.stop:
                        time.sleep(1)
                else:
                    self.events.put(("sys", "Mail read failed: %s. Check that IMAP is on in Gmail settings." % exc))
                    time.sleep(30)
            except Exception as exc:  # noqa: BLE001
                self.events.put(("status", "Reconnecting (%s)" % exc))
                imap = None
                time.sleep(10)
            time.sleep(POLL_SECONDS)

    def poll_once(self, imap):
        imap.select('"[Gmail]/All Mail"', readonly=False)
        typ, data = imap.uid("search", None, 'SUBJECT "instinctchat"')
        uids = [int(u) for u in data[0].split()] if typ == "OK" and data and data[0] else []
        if self.last_uid is None:  # first pass: ignore history
            self.last_uid = max(uids) if uids else 0
            self.hide_from_inbox(imap, uids)
            return
        new = [u for u in uids if u > self.last_uid]
        for uid in sorted(new):
            typ, msgdata = imap.uid("fetch", str(uid), "(RFC822 X-GM-LABELS)")
            if typ != "OK" or not msgdata or not msgdata[0]:
                continue
            head, raw = msgdata[0]
            labels = ""
            m = re.search(rb"X-GM-LABELS \(([^)]*)\)", head if isinstance(head, bytes) else b"")
            if m:
                labels = m.group(1).decode("ascii", "replace")
            msg = email.message_from_bytes(raw)
            subject = decode(msg.get("Subject"))
            if msg["Message-ID"] in self.seen:
                self.last_uid = max(self.last_uid, uid)
                continue
            self.seen.add(msg["Message-ID"])
            low = subject.lower()
            if low.startswith(REPLY_PREFIX):
                self.events.put(("bot", clean_reply(body_text(msg))))
                self.events.put(("status", "Connected as %s" % MAILBOX))
            elif low.startswith(CMD_PREFIX):
                if MAILBOX.lower() in (msg.get("From") or "").lower() and "\\Sent" in labels:
                    cid = subject.split()[-1]
                    self.events.put(("cmdline", (cid, clean_reply(body_text(msg)))))
                else:
                    self.events.put(("sys", "Ignored a command mail that was not sent from this mailbox."))
            self.last_uid = max(self.last_uid, uid)
        self.hide_from_inbox(imap, new)

    def hide_from_inbox(self, imap, uids):
        # Keep chat mail out of the inbox: label it, mark read, remove from Inbox.
        for uid in uids:
            try:
                imap.uid("store", str(uid), "+X-GM-LABELS", "(instinctchat)")
                imap.uid("store", str(uid), "+FLAGS", r"(\Seen)")
                imap.uid("store", str(uid), "-X-GM-LABELS", r"(\Inbox)")
            except Exception:  # noqa: BLE001
                pass

    def ask_password(self, failed=True):
        if self.asking:
            return
        self.asking = True
        try:
            pw = simpledialog.askstring(
                "Instinct Chat password",
                ("That app password was rejected. " if failed else "") +
                "Enter the Gmail app password for %s.\nLeave empty to cancel." % MAILBOX,
                show="*", parent=self.root)
        finally:
            self.asking = False
        if pw and pw.strip():
            self.password = pw.replace(" ", "")
            save_password(self.password)
            self.add("sys", "Password updated. Reconnecting...")
            self.need_pw = False
        elif failed:
            self.add("sys", "No password set. Use Change password to try again.")

    def drain(self):
        try:
            while True:
                kind, text = self.events.get_nowait()
                if kind == "status":
                    self.status.config(text=text)
                elif kind == "auth":
                    self.status.config(text=text)
                    self.ask_password(True)
                elif kind == "cmdline":
                    cid, command = text
                    self.handle_command(cid, command)
                else:
                    self.add(kind, text)
        except queue.Empty:
            pass
        if not self.stop:
            self.root.after(200, self.drain)


def main():
    root = tk.Tk()
    password = load_password()
    if not password:
        password = simpledialog.askstring(
            "Instinct Chat setup",
            "Paste the Gmail app password for %s.\nIt is stored only on this PC." % MAILBOX,
            show="*", parent=root)
        if not password:
            return
        password = password.replace(" ", "")
        save_password(password)
    Chat(root, password)
    root.mainloop()


if __name__ == "__main__":
    main()
