package frc.robot;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
//testing testing Josie was here
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import frc.robot.commands.Autos;
import frc.robot.subsystems.BeltDexerSubsystem.BeltDexerSubsystem;
import frc.robot.subsystems.SlapdownSubsystem.SlapdownSubsystem;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import frc.robot.subsystems.vision.Vision;
import frc.robot.subsystems.vision.VisionIOLimelight;
import yams.mechanisms.swerve.utility.SwerveInputStream;
import static frc.robot.subsystems.vision.VisionConstants.*;
import frc.robot.commands.AutoAlign;

public class RobotContainer
{

  final CommandXboxController driverXbox = new CommandXboxController(0);
  final CommandXboxController operatorXbox = new CommandXboxController(1);

  private final SwerveDriveSubsystem swerve = new SwerveDriveSubsystem();
  private final BeltDexerSubsystem indexer = new BeltDexerSubsystem();
  private final SlapdownSubsystem slapdown = new SlapdownSubsystem();
  // private final Vision vision =  new Vision(
  //               swerve::addVisionMeasurement,
  //               new VisionIOLimelight(camera0Name, swerve::getRotation),
  //               new VisionIOLimelight(camera1N
  // ame, swerve::getRotation));
  private final SendableChooser<Command> autoChooser = new SendableChooser<>();

  private final SwerveInputStream driveAngularVelocity =
      // swerve.getAngularVelocityStream(
      //           driverXbox::getLeftY,
      //           () -> driverXbox.getLeftX(),
      //           () -> driverXbox.getRawAxis(2))
      //       .withAllianceRelativeControl();
      SwerveInputStream.of(swerve.getSwerveDrive(), () -> driverXbox.getLeftY(), () -> driverXbox.getLeftX()).withControllerRotationAxis(() -> -driverXbox.getRightX())
      .withAllianceRelativeControl()
      .deadband(0.1);

  public RobotContainer() {
    configureBindings();
    autoChooser.setDefaultOption("Basic", getAutoBasic());
    autoChooser.addOption("Oven", getAutoOven());
    autoChooser.addOption("Pantry 1", getAutoPantry1());
    autoChooser.addOption("Pantry 2", getAutoPantry2());
    autoChooser.addOption("OvenRed", getAutoOvenRed());
    autoChooser.addOption("PantryRed", getAutoPantryRed());
    autoChooser.addOption("Pantry2Red", getAutoPantry2Red());
    SmartDashboard.putData("Auto Chooser", autoChooser);
  }

  public Command getAutoOven() {
    return Autos.getOven(swerve, indexer, slapdown);
  }

  public Command getAutoBasic() {
    return Autos.getBasic(swerve, slapdown);
  }

  public Command getAutonomousCommand() {
    return autoChooser.getSelected();
  }

  public Command getAutoPantry1() {
    return Autos.getPantry1(swerve, indexer, slapdown);
  }

  public Command getAutoPantry2() {
    return Autos.getPantry2(swerve, indexer, slapdown);
  }

  public Command getAutoPantryRed() {
    return Autos.getPantry1Red(swerve, indexer, slapdown);
  }

  public Command getAutoOvenRed() {
    return Autos.getOvenRed(swerve, indexer, slapdown);
  }

  public Command getAutoPantry2Red() {
    return Autos.getPantry2Red(swerve, indexer, slapdown);
  }

  private void configureBindings()
  {
    RobotModeTriggers.test().whileTrue(Commands.idle(swerve).withName("Live Tuning"));
    //Swerve command binds
    swerve.setDefaultCommand(swerve.drive(driveAngularVelocity));
    driverXbox.povLeft().onTrue(swerve.zeroGyro());
    // driverXbox.povUp().onTrue(swerve.toggleVisionMeasurement());
    // driverXbox.povDown().onTrue(swerve.resetOdometryToZero());
    // driverXbox.povRight().onTrue(new AutoAlign(swerve, driveAngularVelocity));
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