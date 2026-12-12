// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import frc.robot.subsystems.ExampleSubsystem;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.lib.BLine.*;
import frc.robot.subsystems.BeltDexerSubsystem.BeltDexerSubsystem;
import frc.robot.subsystems.SlapdownSubsystem.SlapdownSubsystem;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import edu.wpi.first.math.controller.PIDController;
import frc.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import edu.wpi.first.wpilibj.DriverStation;

public final class Autos {
  /** Example static factory for an autonomous command. */
  public static Command exampleAuto(ExampleSubsystem subsystem) {
    return Commands.sequence(); //subsystem.exampleMethodCommand(), new ExampleCommand(subsystem));
  }

  public static Command getOven(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);

    return BLineCommands.sequence(
        beltDexer.runDexer().withTimeout(5.0),
        pathBuilder.build(new Path("Oven-1")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  public static Command getOvenRed(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);

    return BLineCommands.sequence(
        beltDexer.runDexer().withTimeout(5.0),
        pathBuilder.build(new Path("Oven-1-red")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  public static Command getBasic(SwerveDriveSubsystem swerve, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);

    return BLineCommands.sequence(pathBuilder.build(new Path("Basic-1")), slapdown.groundCommand());
  }

  public static Command getPantry1(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);
     

    return BLineCommands.sequence(
        slapdown.l1Command().withTimeout(1.0),
        slapdown.rollerOutakeCommand().withTimeout(5),
        pathBuilder.build(new Path("Pantry-1")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  public static Command getPantry1Red(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);
     

    return BLineCommands.sequence(
        slapdown.l1Command().withTimeout(1.0),
        slapdown.rollerOutakeCommand().withTimeout(5),
        pathBuilder.build(new Path("Pantry-1-red")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  public static Command getPantry2Red(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);
     

    return BLineCommands.sequence(
        slapdown.l1Command().withTimeout(1.0),
        slapdown.rollerOutakeCommand().withTimeout(5),
        pathBuilder.build(new Path("Pantry-2-red")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  public static Command getPantry2(SwerveDriveSubsystem swerve, BeltDexerSubsystem beltDexer, SlapdownSubsystem slapdown) {
    FollowPath.Builder pathBuilder = new FollowPath.Builder(
        swerve,
        swerve.getSwerveDrive()::getPose,
        swerve.getSwerveDrive()::getRobotRelativeSpeed,
        swerve.getSwerveDrive()::setRobotRelativeChassisSpeeds,
        new PIDController(5.0, 0.0, 0.0),
        new PIDController(3.0, 0.0, 0.0),
        new PIDController(2.0, 0.0, 0.0)
    ).withDefaultShouldFlip()
     .withPoseReset(swerve.getSwerveDrive()::resetOdometry);
    return BLineCommands.sequence(
        slapdown.l1Command().withTimeout(1.0),
        slapdown.rollerOutakeCommand().withTimeout(5),
        pathBuilder.build(new Path("Pantry-2")).withTimeout(5),
        slapdown.groundCommand()
    );
  }

  private Autos() {
    throw new UnsupportedOperationException("This is a utility class!");
  }
}
