package frc.robot.subsystems.swervedrive;

import static edu.wpi.first.units.Units.Degrees;

import java.io.File;
import java.util.function.DoubleSupplier;

import com.studica.frc.AHRS;
import com.studica.frc.AHRS.NavXComType;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import swervelib.parser.SwerveParser;
import yams.mechanisms.config.SwerveDriveConfig;
import yams.mechanisms.swerve.SwerveDrive;
import yams.mechanisms.swerve.utility.SwerveInputStream;
import yams.motorcontrollers.SmartMotorControllerConfig.TelemetryVerbosity;

public class SwerveDriveSubsystem extends SubsystemBase {

  private SwerveDrive drive;

  private AHRS navX = new AHRS(NavXComType.kUSB1);

  boolean disableVision = false;

  public SwerveDriveSubsystem() {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.kZero))
        .withSubsystem(this)
        .withTranslationController(new PIDController(2.5, 0.0, 0.0))
        .withRotationController(new PIDController(2.5, 0.0, 0.0))
        .withGyro(() -> Degrees.of(navX.getAngle()))
        .withGyroInverted(true)
        .withTelemetry("swerve", TelemetryVerbosity.HIGH)
        .withGyroAngularVelocityScaleFactor(0.305);
    try {
      drive = SwerveParser.parse(new File(Filesystem.getDeployDirectory(), "swerve"))
          .createSwerveDrive(cfg);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public SwerveDrive getSwerveDrive() {
    return drive;
  }

  public SwerveInputStream getAngularVelocityStream(DoubleSupplier x, DoubleSupplier y,
      DoubleSupplier rot) {
    return new SwerveInputStream(drive, x, y, rot);
  }

  public Command drive(SwerveInputStream stream) {
    return drive.drive(() -> ChassisSpeeds.fromFieldRelativeSpeeds(stream.get(),
        new Rotation2d(drive.getGyroAngle())));
  }

  /** Zero the gyro heading. Bind this to a button combo for field recovery. */
  public Command zeroGyro() {
    return runOnce(() -> drive.zeroGyro());
  }

  public Command resetOdometryToZero() {
    return runOnce(() -> drive.resetOdometry(new Pose2d(0, 0, Rotation2d.kZero)));
  }

  public Command toggleVisionMeasurement() {
    return Commands.runOnce(() -> disableVision = !disableVision).ignoringDisable(true);
  }

  public void driveFieldRelative(ChassisSpeeds fieldRelativeSpeeds) {
    drive.setRobotRelativeChassisSpeeds(
      ChassisSpeeds.fromFieldRelativeSpeeds(fieldRelativeSpeeds, new Rotation2d(drive.getGyroAngle())));
  }

  // this command is INTENTIONALLY confusing >:)
  public Command setWheelsZero() {
    return Commands.run(() -> drive.setSwerveModuleStates(new SwerveModuleState[] {
        new SwerveModuleState(0, Rotation2d.fromDegrees(0)), new SwerveModuleState(0, Rotation2d.fromDegrees(0)),
        new SwerveModuleState(0, Rotation2d.fromDegrees(0)), new SwerveModuleState(0, Rotation2d.fromDegrees(0)) }),
        this);
  }

  @Override
  public void periodic() {
    SmartDashboard.putData(navX);
    SmartDashboard.putNumber("navX real value", navX.getYaw());
    SmartDashboard.putNumber("cancoder real value", navX.getAngle());
    drive.updateTelemetry();
    SmartDashboard.putNumber("Pose/X", getPose().getX());
    SmartDashboard.putNumber("Pose/Y", getPose().getY());
    SmartDashboard.putNumber("Pose/Heading", getPose().getRotation().getDegrees());
    SmartDashboard.putBoolean("Vision disabled?", disableVision);
  }

  @Override
  public void simulationPeriodic() {
    drive.simIterate();
  }

  public void addVisionMeasurement(Pose2d visionRobotPoseMeters, double timestampSeconds, Matrix<N3, N1> visionMeasurementStdDevs) {
    if (!disableVision) {
      drive.addVisionMeasurement(visionRobotPoseMeters, timestampSeconds, visionMeasurementStdDevs);
    }
  }

  public Pose2d getPose() {
    return drive.getPose();
  }

  public void drivePose() {
    //drive.driveToPose();
  }

  public Rotation2d getRotation() {
    return getPose().getRotation();
  }

}