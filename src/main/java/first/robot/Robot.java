package first.robot;

import first.robot.mechanisms.Vision;
import java.util.Arrays;
import first.robot.constants.DriverConstants;
import first.robot.mechanisms.Drivetrain;
import first.robot.mechanisms.ExampleMechanism;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.button.CommandGamepad;
import org.wpilib.framework.OpModeRobot;

public class Robot extends OpModeRobot {
  // 這裡只「建立」機構和手把；按鍵綁定寫在各個 OpMode（例如 DriverTeleop）裡
  final Vision vision = new Vision();
  private int visionTestCounter = 0;
  final ExampleMechanism exampleMechanism = new ExampleMechanism();
  final Drivetrain drivetrain = new Drivetrain();
  final CommandGamepad driverController =
      new CommandGamepad(DriverConstants.DRIVER_CONTROLLER_PORT);

  public Robot() {}

  @Override
  public void robotPeriodic() {
    // 指令排程器：每 20ms 跑一次，所有指令都是靠它在動（整個專案只能呼叫一次）
    
    Scheduler.getDefault().run();

    visionTestCounter++;

    if (visionTestCounter % 50 == 0) {
        System.out.println(Arrays.toString(vision.getTargetData()));
    }
  
    Scheduler.getDefault().run();
  }
}
