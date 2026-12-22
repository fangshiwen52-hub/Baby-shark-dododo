package first.robot.mechanisms;

import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.networktables.DoubleArraySubscriber;

public class Vision {

    private final DoubleArraySubscriber targetData =
        NetworkTableInstance.getDefault()
            .getDoubleArrayTopic("/limelight/t2d")
            .subscribe(new double[0]);

    public double[] getTargetData() {
        return targetData.get();
    }
}