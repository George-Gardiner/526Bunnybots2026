package frc.robot;
import edu.wpi.first.wpilibj2.command.button.CommandGenericHID;
import edu.wpi.first.wpilibj2.command.button.Trigger;

public class DanceDanceRev extends CommandGenericHID {

    public DanceDanceRev(int port) {
        super(port);
    }

    public Trigger triggerButton() {
        return button(1);
    }

    public Trigger thumbButton() {
        return button(2);
    }

    public double getX() {
        return getRawAxis(0);
    }

    public double getY() {
        return getRawAxis(1);
    }
}
