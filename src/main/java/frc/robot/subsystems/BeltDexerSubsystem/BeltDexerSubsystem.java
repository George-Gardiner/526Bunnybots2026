package frc.robot.subsystems.BeltDexerSubsystem;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkLowLevel;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.BeltDexerConstants;

public class BeltDexerSubsystem extends SubsystemBase {
    private SparkMax wheelMotor;
    private SparkMax beltMotor;
    private SparkClosedLoopController wheelPid;
    private SparkClosedLoopController beltPid;

    public BeltDexerSubsystem() {
        wheelMotor = new SparkMax(BeltDexerConstants.wheelMotorID, SparkLowLevel.MotorType.kBrushless);
        beltMotor = new SparkMax(BeltDexerConstants.beltMotorID, SparkLowLevel.MotorType.kBrushless);
        SparkMaxConfig wheelConfig = new SparkMaxConfig();
        SparkMaxConfig beltConfig = new SparkMaxConfig();
        wheelConfig.inverted(BeltDexerConstants.invertWheel);
        beltConfig.inverted(BeltDexerConstants.invertBelt);
        wheelConfig.idleMode(SparkBaseConfig.IdleMode.kCoast);
        beltConfig.idleMode(SparkBaseConfig.IdleMode.kCoast);
        wheelConfig.smartCurrentLimit(40);
        beltConfig.smartCurrentLimit(40);
        wheelConfig.encoder
                .positionConversionFactor(BeltDexerConstants.wheelRelativeEncoderPositionConversionFactor)
                .velocityConversionFactor(BeltDexerConstants.wheelRelativeEncoderVelocityConversionFactor);
        beltConfig.encoder
                .positionConversionFactor(BeltDexerConstants.beltRelativeEncoderPositionConversionFactor)
                .velocityConversionFactor(BeltDexerConstants.beltRelativeEncoderVelocityConversionFactor);
        wheelConfig.closedLoop
                .pid(BeltDexerConstants.wheelMotorP, BeltDexerConstants.wheelMotorI, BeltDexerConstants.wheelMotorD);
        beltConfig.closedLoop
                .pid(BeltDexerConstants.beltMotorP, BeltDexerConstants.beltMotorI, BeltDexerConstants.beltMotorD);
        wheelMotor.configure(wheelConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        beltMotor.configure(beltConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

        wheelPid = wheelMotor.getClosedLoopController();
        beltPid = beltMotor.getClosedLoopController();
    }

    public void setWheelMotorPosition(double position) { // in rotations according to setSetpoint, but will be converted to degrees by the encoder conversion factor maybe, idk, maybe not
        wheelPid.setSetpoint(position, SparkBase.ControlType.kPosition);
    }

    public void setBeltMotorPosition(double position) {
        beltPid.setSetpoint(position, SparkBase.ControlType.kPosition);
    }
 
    public void setWheelMotorVelocity(double velocity) { // in RPM
        wheelPid.setSetpoint(velocity, SparkBase.ControlType.kVelocity);
    }

    public void setBeltMotorVelocity(double velocity) {
        beltPid.setSetpoint(velocity, SparkBase.ControlType.kVelocity);
    }

    public void setWheelMotorPower(double power) { // PWM/Duty cycle - accepts range from -1.0 to 1.0
        wheelMotor.set(power);
    }

    public void setBeltMotorPower(double power) {
        beltMotor.set(power);
    }

    public void stop() {
        wheelMotor.stopMotor();
        beltMotor.stopMotor();
    }

    public Command runDexer() {
        return Commands.startEnd(
            () -> {
                setWheelMotorVelocity(-BeltDexerConstants.wheelMotorSpeed);
                setBeltMotorVelocity(-BeltDexerConstants.beltMotorSpeed);
            },
            () -> {
                stop();
            },
            this
        );
    }

    public Command runReverseDexer() {
        return Commands.startEnd(
            () -> {
                setWheelMotorVelocity(BeltDexerConstants.wheelMotorSpeed);
                setBeltMotorVelocity(BeltDexerConstants.beltMotorSpeed);
            },
            () -> {
                stop();
            },
            this
        );
    }
}
