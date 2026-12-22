package first.robot.mechanisms;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.constants.DriveConstants;
import java.util.function.DoubleSupplier;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.drive.DifferentialDrive;

/** Tank 底盤：左右各一顆 NEO + SPARK MAX。 */
public class Drivetrain implements Mechanism {
  // 建立兩顆 SPARK MAX：CAN 埠、CAN ID、馬達種類（NEO 是無刷 = kBrushless）
  private final SparkMax leftMotor =
      new SparkMax(DriveConstants.CAN_PORT, DriveConstants.LEFT_MOTOR_ID, MotorType.kBrushless);
  private final SparkMax rightMotor =
      new SparkMax(DriveConstants.CAN_PORT, DriveConstants.RIGHT_MOTOR_ID, MotorType.kBrushless);

  // WPILib 的差速底盤工具，幫我們處理 tank / arcade 的數學。
  // 它內建 MotorSafety：超過 0.1 秒沒收到新指令就自動把馬達歸零。
  private final DifferentialDrive drive =
      new DifferentialDrive(leftMotor::setThrottle, rightMotor::setThrottle);

  // 兩顆控制器都設定成功才是 true；失敗就不准開車
  private final boolean configured;

  public Drivetrain() {
    validateConstants();

    SparkMaxConfig leftConfig = new SparkMaxConfig();
    leftConfig
        .inverted(DriveConstants.LEFT_INVERTED)
        .idleMode(IdleMode.kBrake) // 放開搖桿時煞車，不會一直滑
        .smartCurrentLimit(DriveConstants.CURRENT_LIMIT_AMPS);

    SparkMaxConfig rightConfig = new SparkMaxConfig();
    rightConfig
        .inverted(DriveConstants.RIGHT_INVERTED)
        .idleMode(IdleMode.kBrake)
        .smartCurrentLimit(DriveConstants.CURRENT_LIMIT_AMPS);

    // 把設定寫進控制器：先重設成安全預設值，再存起來，斷電也不會不見
    REVLibError leftResult =
        leftMotor.configure(
            leftConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    REVLibError rightResult =
        rightMotor.configure(
            rightConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    // 設定失敗（例如 CAN ID 錯、線沒接）：印出錯誤，而且不讓底盤動，
    // 免得反轉或電流限制沒設好就開車
    configured = leftResult == REVLibError.kOk && rightResult == REVLibError.kOk;
    if (!configured) {
      System.err.println(
          "[Drivetrain] SPARK MAX 設定失敗，底盤已鎖住。左(ID "
              + DriveConstants.LEFT_MOTOR_ID
              + "): "
              + leftResult
              + "，右(ID "
              + DriveConstants.RIGHT_MOTOR_ID
              + "): "
              + rightResult);
    }

    drive.setMaxOutput(DriveConstants.MAX_OUTPUT);
  }

  /** 開機時檢查常數是不是合理，打錯字就直接報錯，不要帶著錯的數字上場。 */
  private static void validateConstants() {
    if (!Double.isFinite(DriveConstants.MAX_OUTPUT)
        || DriveConstants.MAX_OUTPUT <= 0.0
        || DriveConstants.MAX_OUTPUT > 1.0) {
      throw new IllegalStateException(
          "DriveConstants.MAX_OUTPUT 必須在 0 到 1 之間，現在是 " + DriveConstants.MAX_OUTPUT);
    }
    if (DriveConstants.CURRENT_LIMIT_AMPS <= 0 || DriveConstants.CURRENT_LIMIT_AMPS > 80) {
      throw new IllegalStateException(
          "DriveConstants.CURRENT_LIMIT_AMPS 必須在 1 到 80 之間，現在是 "
              + DriveConstants.CURRENT_LIMIT_AMPS);
    }
    if (DriveConstants.LEFT_MOTOR_ID == DriveConstants.RIGHT_MOTOR_ID) {
      throw new IllegalStateException("左右馬達的 CAN ID 不能一樣");
    }
  }

  /**
   * 回傳一個「一直用搖桿數值開 arcade drive」的指令，適合當預設指令。
   *
   * @param xSpeed 前後速度，往前是正
   * @param zRotation 轉向速度，往左轉（逆時針）是正
   */
  public Command arcadeDriveCommand(DoubleSupplier xSpeed, DoubleSupplier zRotation) {
    // runRepeatedly：每 20ms 執行一次括號裡的動作，每輪都會讓出給 Scheduler
    return runRepeatedly(
            () -> {
              if (configured) {
                drive.arcadeDrive(xSpeed.getAsDouble(), zRotation.getAsDouble());
              } else {
                drive.stopMotor();
              }
            })
        // 預設指令優先權要比一般指令低，其他底盤指令才能隨時接手
        .withPriority(Command.DEFAULT_PRIORITY - 1)
        // 被取消時（換模式、被別的指令搶走）馬上停車
        .whenCanceled(drive::stopMotor)
        .named("Arcade Drive");
  }
}
