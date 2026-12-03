package frc.robot;
import edu.wpi.first.wpilibj2.command.button.CommandStadiaController;
//testing testing Josie was here
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import frc.robot.subsystems.BeltDexerSubsystem.BeltDexerSubsystem;
import frc.robot.subsystems.SlapdownSubsystem.SlapdownSubsystem;
import yams.mechanisms.swerve.utility.SwerveInputStream;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.wpilibj2.command.Commands;
//a 0.3
//b 0.9

public class RobotContainer
{

  final CommandXboxController driverXbox = new CommandXboxController(0);
  final CommandXboxController operatorXbox = new CommandXboxController(1);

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
    //Swerve command binds
    swerve.setDefaultCommand(swerve.drive(driveAngularVelocity));
    driverXbox.povLeft().onTrue(swerve.zeroGyro());
    //driverXbox.povRight().onTrue(swerve.setWheelsZero());
    // Slapdown command binds
    driverXbox.b().onTrue(slapdown.stowCommand());
    driverXbox.y().onTrue(slapdown.l1Command());
    driverXbox.x().onTrue(slapdown.transferCommand());
    driverXbox.a().onTrue(slapdown.groundCommand());
    operatorXbox.b().onTrue(slapdown.stowCommand());
    operatorXbox.y().onTrue(slapdown.l1Command());
    operatorXbox.x().onTrue(slapdown.transferCommand());
    operatorXbox.a().onTrue(slapdown.groundCommand());
    //driverXbox.x().onTrue(); someday vision...
    driverXbox.leftTrigger().whileTrue(slapdown.rollerIntakeCommand());
    driverXbox.rightTrigger().whileTrue(slapdown.rollerOutakeCommand());
    operatorXbox.leftTrigger().whileTrue(slapdown.rollerIntakeCommand());
    operatorXbox.rightTrigger().whileTrue(slapdown.rollerOutakeCommand());
    //driverXbox.rightStick().onTrue(slapdown.stowCommand());
    //Indexer command binds
    driverXbox.leftBumper().whileTrue(indexer.runReverseDexer());
    driverXbox.rightBumper().whileTrue(indexer.runDexer());
    operatorXbox.leftBumper().whileTrue(indexer.runReverseDexer());
    operatorXbox.rightBumper().whileTrue(indexer.runDexer());
  }
}