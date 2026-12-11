package frc.robot.subsystems;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.math.MathUtil;

import com.malfunctionz.malfunctionboard.nt.MalfunctionBoard;
import com.malfunctionz.malfunctionboard.nt.datatypes.*;

import frc.robot.Constants;
import frc.robot.Constants.DriveConstants;
import frc.robot.utilities.Utilities;

public class DriveSubsystem extends SubsystemBase
{
    SparkMax frontLeftMotor;
    SparkMax frontRightMotor;
    SparkMax backRightMotor;
    SparkMax backLeftMotor;

    @SuppressWarnings("removal")
    public DriveSubsystem()
    {
        frontLeftMotor = new SparkMax(DriveConstants.kFrontLeftMotorID, MotorType.kBrushless);
        frontRightMotor = new SparkMax(DriveConstants.kFrontRightMotorID, MotorType.kBrushless);
        //backRightMotor = new SparkMax(Constants.DriveConstants.kBackRightMotorID, MotorType.kBrushless);
        //backLeftMotor = new SparkMax(Constants.DriveConstants.kBackLeftMotorID, MotorType.kBrushless);

        frontLeftMotor.configure(DriveConstants.kLeftMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        //backLeftMotor.configure(Constants.DriveConstants.kLeftMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        frontRightMotor.configure(DriveConstants.kRightMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        //backRightMotor.configure(Constants.DriveConstants.kRightMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    }

    public void drive(double forward, double steer)
    {
        drive(forward, steer, 0.0);
    }

    public void drive(double forward, double steer, double braking)
    {
        forward = MathUtil.applyDeadband(forward, DriveConstants.kDriveDeadband);
        steer = MathUtil.applyDeadband(steer, DriveConstants.kDriveDeadband); 

        double speed = Math.sqrt(forward * forward + steer * steer);
        if (speed < Constants.kEpsilon)
        {
            stopAllMotors();
            return;
        }

        double leftThrottle = Utilities.clamp(steer - forward, -1.0, 1.0) * Constants.DriveConstants.kDriveSpeed;
        double rightThrottle = -Utilities.clamp(-steer - forward, -1.0, 1.0) * Constants.DriveConstants.kDriveSpeed;

        double brakeFactor = 1.0 - braking;
        leftThrottle *= brakeFactor;
        rightThrottle *= brakeFactor;

        frontLeftMotor.set(leftThrottle);
        //backLeftMotor.set(leftThrottle);

        frontRightMotor.set(rightThrottle);
        //backRightMotor.set(rightThrottle);

        MalfunctionBoard.writeData("leftthrottle", new MBDouble(leftThrottle));
        MalfunctionBoard.writeData("rightthrottle", new MBDouble(rightThrottle));
    }

    public void stopAllMotors()
    {
        frontLeftMotor.stopMotor();
        //backLeftMotor.stopMotor();
        frontRightMotor.stopMotor();
        //backRightMotor.stopMotor();

        MalfunctionBoard.writeData("leftthrottle", new MBDouble(0.0));
        MalfunctionBoard.writeData("rightthrottle", new MBDouble(0.0));
    }
}
