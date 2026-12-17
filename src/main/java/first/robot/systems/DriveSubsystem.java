package first.robot.systems;
import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import frc.robot.Constants.DriveConstants;
import java.util.function.DoubleSupplier;
import org.wpilib.command2.Command;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.drive.DifferentialDrive;

public class DriveSubsystem extends SubsystemBase {
  // 建立兩顆 SPARK MAX：CAN 埠、CAN ID、馬達種類（NEO 是無刷 = kBrushless）
  private final SparkMax leftMotor =
      new SparkMax(DriveConstants.CAN_PORT, DriveConstants.LEFT_MOTOR_ID, MotorType.kBrushless);
  private final SparkMax rightMotor =
      new SparkMax(DriveConstants.CAN_PORT, DriveConstants.RIGHT_MOTOR_ID, MotorType.kBrushless);

  // WPILib 的差速底盤工具，幫我們處理 tank / arcade 的數學
  private final DifferentialDrive drive =
      new DifferentialDrive(leftMotor::setThrottle, rightMotor::setThrottle);

  public DriveSubsystem() {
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
    leftMotor.configure(leftConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    rightMotor.configure(
        rightConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    drive.setMaxOutput(DriveConstants.MAX_OUTPUT);
  }

  /** 回傳一個「一直用搖桿數值開 tank drive」的指令。 */
  public Command tankDriveCommand(DoubleSupplier leftSpeed, DoubleSupplier rightSpeed) {
    return run(() -> drive.tankDrive(leftSpeed.getAsDouble(), rightSpeed.getAsDouble()));
  }
}
