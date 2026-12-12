// // Copyright (c) FIRST and other WPILib contributors.
// // Open Source Software; you can modify and/or share it under the terms of
// // the WPILib BSD license file in the root directory of this project.

// package frc.robot;

// /**
//  * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
//  * constants. This class should not be used for any other purpose. All constants should be declared
//  * globally (i.e. public static). Do not put anything functional in this class.
//  *
//  * <p>It is advised to statically import this class (or one of its inner classes) wherever the
//  * constants are needed, to reduce verbosity.
//  */
// public final class Constants {
//   public static class OperatorConstants {
//     public static final int kDriverControllerPort = 0;
//   }
// }
// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;
/**
 * The Constants class provides a convenient place for teams to hold robot-wide numerical or boolean
 * constants. This class should not be used for any other purpose. All constants should be declared
 * globally (i.e. public static). Do not put anything functional in this class.
 *
 * <p>It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants {
  public static class OperatorConstants {
    public static final int kDriverControllerPort = 0;
  }
  public static class BeltDexerConstants {
    public static final int wheelMotorID = 14;
    public static final int beltMotorID = 15;
    public static final double wheelGearRatio = 1;
    public static final double beltGearRatio = 3;
    public static final boolean invertWheel = false;
    public static final boolean invertBelt = false;
    public static final double wheelMotorP = 1;
    public static final double wheelMotorI = 0;
    public static final double wheelMotorD = 0;
    public static final double beltMotorP = 1;
    public static final double beltMotorI = 0;
    public static final double beltMotorD = 0;
    public static final double wheelMotorSpeed = 5000;
    public static final double beltMotorSpeed = 4000;
    public static final double beltRelativeEncoderVelocityConversionFactor = 1.0 / BeltDexerConstants.beltGearRatio;
    public static final double beltRelativeEncoderPositionConversionFactor = 360.0 / BeltDexerConstants.beltGearRatio;  
    public static final double wheelRelativeEncoderVelocityConversionFactor = 1.0 / BeltDexerConstants.wheelGearRatio;
    public static final double wheelRelativeEncoderPositionConversionFactor = 360.0 / BeltDexerConstants.wheelGearRatio;                                                          
  }
  public static class SlapdownConstants {
    public static final double rollerVelocity = 3000;
    public static final double rollerP = 0.0001;
    public static final double rollerI = 0.000001;
    public static final double rollerD = 0;
    public static final int pivotMotorLeftID = 16;
    public static final int pivotMotorRightID = 17;
    public static final int rollerMotorID = 18;
    public static final boolean invertPivot = false;
    public static final boolean invertRoller = true;
    public static final int pivotCurrentLimit = 40;
    public static final int rollerCurrentLimit = 40;
    public static final double pivotP = 0.008;
    public static final double pivotI = 0.000003;
    public static final double pivotD = 0;//.2;
    public static final double pivotKcos = .58; //in voltage
    public static final double pivotStowAngle = 17;
    public static final double pivotL1Angle = 65;
    public static final double pivotTransferAngle = 105 ; //122 old. also its not transfer anymore its ramp. change later (never)
    public static final double pivotGroundAngle = 142;
    public static final double horizontalAngle = 136.5;
    public static final double rollerDutyCycleSpeed = 0.1;
    public static final int pivotGearRatio = 96;
    public static final int rollerGearRatio = 3;
    public static final double rollerRelativeEncoderVelocityConversionFactor = 1.0/rollerGearRatio;
    public static final double pivotRelativeEncoderVelocityConversionFactor = 1.0/pivotGearRatio;
    public static final double pivotRelativeEncoderPositionConversionFactor = 360.0/pivotGearRatio;
    public static final double pivotAbsoluteEncoderPositionConversionFactor = 360.0;
  } 
}
