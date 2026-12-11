package frc.robot.subsystems;

import com.revrobotics.AbsoluteEncoder;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.math.MathUtil;

import com.malfunctionz.malfunctionboard.nt.MalfunctionBoard;
import com.malfunctionz.malfunctionboard.nt.datatypes.*;

import frc.robot.Constants;
import frc.robot.Constants.ArmConstants;

public class ArmSubsystem extends SubsystemBase
{
    SparkMax armMotor;
    AbsoluteEncoder armEncoder;

    double targetPosition;
    double throttle = 0.0;

    @SuppressWarnings("removal")
    public ArmSubsystem()
    {
        armMotor = new SparkMax(ArmConstants.kArmMotorID, MotorType.kBrushless);
        armMotor.configure(ArmConstants.kArmMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        
        armEncoder = armMotor.getAbsoluteEncoder();
    }

    public void goToRest()
    {
        targetPosition = ArmConstants.kRestAngle;
        throttle = 1.0;
    }

    public void stickInput(double input)
    {
        input = MathUtil.applyDeadband(input, ArmConstants.kArmDeadband);
        if (Math.abs(input) < Constants.kEpsilon) return;
        throttle = Math.abs(input);

        if (input < -Constants.kEpsilon) targetPosition = ArmConstants.kMaxAngle;
        else if (input > Constants.kEpsilon) targetPosition = ArmConstants.kMinAngle;
    }

    public void moveArm()
    {
        MalfunctionBoard.writeData("armpos", new MBDouble(armEncoder.getPosition()));
        MalfunctionBoard.writeData("arminput", new MBDouble(throttle));

        if (Math.abs(throttle) < Constants.kEpsilon)
        {
            armMotor.stopMotor();
            return;
        }

        double pos = armEncoder.getPosition();

        double speed = ArmConstants.kArmSpeed * throttle;
        if (pos < targetPosition) speed *= -1;

        double dist = Math.abs(armEncoder.getPosition() - targetPosition);
        if (dist < Constants.kEpsilon)
        {
            armMotor.stopMotor();
            return;
        }
        if (dist <= ArmConstants.kDecayStartAngle) speed *= dist / ArmConstants.kDecayStartAngle;

        armMotor.set(speed);
    }
}
