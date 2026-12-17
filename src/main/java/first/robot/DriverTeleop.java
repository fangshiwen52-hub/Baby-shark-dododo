package first.robot;

import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;

/**
 * 手動控制模式。在 Driver Station 選「Driver Teleop」、按 Enable 就能開。
 *
 * <p>OpModeRobot 會自動找到加了 {@code @Teleop} 的類別，不用手動註冊。 按鍵綁定寫在建構子裡，只在這個模式被選到時有效。
 *
 * <p>按鍵配置：左搖桿 Y 控左輪，右搖桿 Y 控右輪（tank drive）。
 */
@Teleop(name = "Driver Teleop")
public class DriverTeleop implements OpMode {
  public DriverTeleop(Robot robot) {
    var drivetrain = robot.drivetrain;
    var driver = robot.driverController;

    // 預設指令：沒有其他指令在用底盤時，就一直執行 tank drive
    // 搖桿往前推得到的是負數，所以加負號讓「往前推 = 往前開」
    drivetrain.setDefaultCommand(
        drivetrain.tankDriveCommand(() -> -driver.getLeftY(), () -> -driver.getRightY()));
  }
}
