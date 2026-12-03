package frc.robot;
import edu.wpi.first.wpilibj2.command.button.CommandStadiaController;
//testing testing Josie was here
import edu.wpi.first.wpilibj2.command.button.CommandGenericHID;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import frc.robot.Constants.OperatorConstants;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import frc.robot.subsystems.BeltDexerSubsystem.BeltDexerSubsystem;
import frc.robot.subsystems.BeltDexerSubsystem.SlapdownSubsystem;
import yams.mechanisms.swerve.utility.SwerveInputStream;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.wpilibj2.command.Commands;

public class RobotContainer
{

  // Driver: Xbox controller, drives the swerve only
  final CommandXboxController driverXbox = new CommandXboxController(OperatorConstants.kDriverControllerPort);
  // Operator: DDR dance pad (PS2 pad through a USB adapter, shows up as a generic HID)
  final CommandGenericHID operatorPad = new CommandGenericHID(OperatorConstants.kOperatorControllerPort);

  private final SwerveDriveSubsystem swerve = new SwerveDriveSubsystem();
  private final BeltDexerSubsystem indexer = new BeltDexerSubsystem();
  private final SlapdownSubsystem slapdown = new SlapdownSubsystem();

  private final SwerveInputStream driveAngularVelocity =
      // swerve.getAngularVelocityStream(
      //           driverXbox::getLeftY,
      //           () -> driverXbox.getLeftX(),
      //           () -> driverXbox.getRawAxis(2))
      //       .withAllianceRelativeControl();
      SwerveInputStream.of(swerve.getSwerveDrive(), () -> driverXbox.getLeftY(), () -> driverXbox.getLeftX()).withControllerRotationAxis(() -> -driverXbox.getRightX())
      .withAllianceRelativeControl()
      .deadband(0.1);

  public RobotContainer()
  {
    configureBindings();
  }

  private void configureBindings()
  {
    RobotModeTriggers.test().whileTrue(Commands.idle(swerve).withName("Live Tuning"));
    configureDriverBindings();
    configureOperatorBindings();
  }

  /** Driver controller (Xbox, port 0): driving and gyro reset only. */
  private void configureDriverBindings()
  {
    //Swerve command binds
    swerve.setDefaultCommand(swerve.drive(driveAngularVelocity));
    driverXbox.povLeft().onTrue(swerve.zeroGyro());
    //driverXbox.povRight().onTrue(swerve.setWheelsZero());
    //driverXbox.x().onTrue(); someday vision...
  }

  /**
   * Operator controller (dance pad, port 1): slapdown and indexer.
   * Arrows pick the slapdown position, corner buttons run the rollers and indexer.
   */
  private void configureOperatorBindings()
  {
    // Slapdown position: arrows
    operatorPad.povUp().onTrue(slapdown.stowCommand());
    operatorPad.povRight().onTrue(slapdown.transferCommand());
    operatorPad.povLeft().onTrue(slapdown.l1Command());
    operatorPad.povDown().onTrue(slapdown.groundCommand());
    // Slapdown rollers: square = intake, circle = outtake
    operatorPad.button(OperatorConstants.kPadSquare).whileTrue(slapdown.rollerIntakeCommand());
    operatorPad.button(OperatorConstants.kPadCircle).whileTrue(slapdown.rollerOutakeCommand());
    //Indexer command binds: triangle = forward, cross = reverse
    operatorPad.button(OperatorConstants.kPadTriangle).whileTrue(indexer.runDexer());
    operatorPad.button(OperatorConstants.kPadCross).whileTrue(indexer.runReverseDexer());
  }
}
