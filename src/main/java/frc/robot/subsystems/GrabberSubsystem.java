package frc.robot.subsystems;

import edu.wpi.first.wpilibj.Servo;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

import frc.robot.Constants.GrabberConstants;

public class GrabberSubsystem extends SubsystemBase
{
    boolean closed = false;
    Servo grabberServo;

    public GrabberSubsystem()
    {
        grabberServo = new Servo(GrabberConstants.kGrabberServoID);
        grabberServo.setAngle(GrabberConstants.kReleaseAngle);
    }

    public void toggle()
    {
        grabberServo.setAngle(closed ? GrabberConstants.kReleaseAngle : GrabberConstants.kGrabAngle);
        closed = !closed;
    }
}
