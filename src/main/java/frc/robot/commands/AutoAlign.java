package frc.robot.commands;

import static frc.robot.subsystems.vision.VisionConstants.aprilTagLayout;

import edu.wpi.first.apriltag.AprilTag;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import java.util.List;
import org.littletonrobotics.junction.Logger;
import yams.mechanisms.swerve.utility.SwerveInputStream;

public class AutoAlign extends Command {
  private static final double kP = 4.0;
  private static final double kI = 0.0;
  private static final double kD = 0.0;
  private static final double maxOmegaRadPerSec = Math.toRadians(360);
  private static final double toleranceDeg = 2.0;
  private static final double switchMarginMeters = 0.3;
  private static final boolean allowBackFacing = true;

  private final SwerveDriveSubsystem swerve;
  private final SwerveInputStream driverInput;
  private final PIDController headingPid = new PIDController(kP, kI, kD);
  private final List<AprilTag> tags = aprilTagLayout.getTags();

  private AprilTag targetTag;
  private boolean faceWithBack;

  public AutoAlign(SwerveDriveSubsystem swerve, SwerveInputStream driverInput) {
    this.swerve = swerve;
    this.driverInput = driverInput;
    headingPid.enableContinuousInput(-Math.PI, Math.PI);
    headingPid.setTolerance(Math.toRadians(toleranceDeg));
    addRequirements(swerve);
  }

  @Override
  public void initialize() {
    Pose2d pose = swerve.getPose();
    targetTag = nearestTag(pose.getTranslation());
    faceWithBack = shouldFaceWithBack(pose, targetTag);
    headingPid.reset();
  }

  @Override
  public void execute() {
    Pose2d pose = swerve.getPose();
    Translation2d robot = pose.getTranslation();

    AprilTag closest = nearestTag(robot);
    if (closest.ID != targetTag.ID
        && distanceTo(robot, closest) + switchMarginMeters < distanceTo(robot, targetTag)) {
      targetTag = closest;
      faceWithBack = shouldFaceWithBack(pose, targetTag);
    }

    Rotation2d desiredHeading = angleToTag(pose, targetTag);
    if (faceWithBack) {
      desiredHeading = desiredHeading.plus(Rotation2d.kPi);
    }

    double omega =
        MathUtil.clamp(
            headingPid.calculate(pose.getRotation().getRadians(), desiredHeading.getRadians()),
            -maxOmegaRadPerSec,
            maxOmegaRadPerSec);

    ChassisSpeeds driver = driverInput.get();
    swerve.driveFieldRelative(
        new ChassisSpeeds(driver.vxMetersPerSecond, driver.vyMetersPerSecond, omega));

    Logger.recordOutput("AutoAlign/TargetTagID", targetTag.ID);
    Logger.recordOutput("AutoAlign/TargetTagPose", targetTag.pose.toPose2d());
    Logger.recordOutput("AutoAlign/DesiredHeadingDeg", desiredHeading.getDegrees());
    Logger.recordOutput("AutoAlign/FacingWithBack", faceWithBack);
    Logger.recordOutput("AutoAlign/Aimed", isAimed());
  }

  @Override
  public void end(boolean interrupted) {
    Logger.recordOutput("AutoAlign/Aimed", false);
  }

  public boolean isAimed() {
    return headingPid.atSetpoint();
  }

  private boolean shouldFaceWithBack(Pose2d pose, AprilTag tag) {
    if (!allowBackFacing) {
      return false;
    }
    Rotation2d error = angleToTag(pose, tag).minus(pose.getRotation());
    return Math.abs(error.getRadians()) > Math.PI / 2;
  }

  private AprilTag nearestTag(Translation2d robot) {
    AprilTag best = tags.get(0);
    for (AprilTag tag : tags) {
      if (distanceTo(robot, tag) < distanceTo(robot, best)) {
        best = tag;
      }
    }
    return best;
  }

  private static double distanceTo(Translation2d robot, AprilTag tag) {
    return robot.getDistance(tag.pose.toPose2d().getTranslation());
  }

  private static Rotation2d angleToTag(Pose2d robot, AprilTag tag) {
    Translation2d diff = tag.pose.toPose2d().getTranslation().minus(robot.getTranslation());
    return new Rotation2d(diff.getX(), diff.getY());
  }
}