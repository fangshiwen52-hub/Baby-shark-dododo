package first.robot;
import frc.robot.Constants.OperatorConstants;
import frc.robot.subsystems.DriveSubsystem;
import org.wpilib.command2.Command;
import org.wpilib.command2.button.CommandGamepad;

public class RobotContainer {
  private final DriveSubsystem driveSubsystem = new DriveSubsystem();

  // 2027 用 CommandGamepad 讀 Xbox 手把
  private final CommandGamepad driverController =
      new CommandGamepad(OperatorConstants.DRIVER_CONTROLLER_PORT);

  public RobotContainer() {
    configureBindings();
  }

  private void configureBindings() {
    // 預設指令：沒有其他指令在用底盤時，就一直執行這個
    // 搖桿往前推得到的是負數，所以加負號讓「往前推 = 往前開」
    driveSubsystem.setDefaultCommand(
        driveSubsystem.tankDriveCommand(
            () -> -driverController.getLeftY(), () -> -driverController.getRightY()));
  }

  public Command getAutonomousCommand() {
    // 還沒有自動模式，先回傳 null（Robot.java 會檢查 null，不會當掉）
    return null;
  }
}
