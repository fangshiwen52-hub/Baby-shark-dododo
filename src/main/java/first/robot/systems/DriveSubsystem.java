package first.robot.systems;

import com.revrobotics.PersistMode;
import com.revrobotics.REVLibError;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import first.robot.constants.DriveConstants;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.drive.DifferentialDrive;

/** 左右各一顆 NEO，兩側一起取得或釋放底盤控制權。 */
public final class DriveSubsystem implements Mechanism {
  private SparkMax leftMotor;
  private SparkMax rightMotor;
  private DifferentialDrive drive;
  private volatile boolean ready;
  private volatile boolean centered;

  public DriveSubsystem() {
    if (!DriveConstants.isConfigured()) {
      System.err.println("Drive disabled: check first.robot.constants.DriveConstants");
      return;
    }
    try {
      leftMotor = new SparkMax(
          DriveConstants.CAN_PORT, DriveConstants.LEFT_MOTOR_ID, MotorType.kBrushless);
      rightMotor = new SparkMax(
          DriveConstants.CAN_PORT, DriveConstants.RIGHT_MOTOR_ID, MotorType.kBrushless);

      var leftStatus = configure(leftMotor, DriveConstants.LEFT_INVERTED);
      var rightStatus = configure(rightMotor, DriveConstants.RIGHT_INVERTED);
      if (leftStatus != REVLibError.kOk || rightStatus != REVLibError.kOk) {
        disableDrive("configure: left=" + leftStatus + ", right=" + rightStatus);
        return;
      }

      drive = new DifferentialDrive(
          value -> setMotor(leftMotor, value), value -> setMotor(rightMotor, value));
      drive.setDeadband(DriveConstants.DEADBAND);
      drive.setMaxOutput(DriveConstants.MAX_OUTPUT);
      ready = true;
      stopAndReset();
    } catch (RuntimeException failure) {
      disableDrive("initialization: " + failure);
    }
  }

  private static REVLibError configure(SparkMax motor, boolean inverted) {
    var config = new SparkMaxConfig();
    config.inverted(inverted);
    config.idleMode(IdleMode.kBrake);
    config.smartCurrentLimit(DriveConstants.CURRENT_LIMIT_AMPS);
    return motor.configure(
        config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  public boolean isReady() {
    return ready;
  }

  /** 連線狀態與兩個 Y 軸每個週期重新取樣，正值代表朝車頭方向。 */
  public Command tankDriveCommand(
      BooleanSupplier connected, DoubleSupplier leftSpeed, DoubleSupplier rightSpeed) {
    Objects.requireNonNull(connected);
    Objects.requireNonNull(leftSpeed);
    Objects.requireNonNull(rightSpeed);
    return runRepeatedly(() -> updateTank(connected, leftSpeed, rightSpeed))
        // TODO: 找到 2027 版「指令被取消時執行」的方法後，在這裡補回 stopAndReset()。
        // 目前少了這層保護：駕駛指令被其他指令中斷時，馬達不會自動停止。
        .withPriority(Command.LOWEST_PRIORITY)
        .named("Drive/TankTeleop");
  }

  private void updateTank(
      BooleanSupplier connected, DoubleSupplier leftSpeed, DoubleSupplier rightSpeed) {
    if (!ready) {
      return;
    }
    try {
      if (!connected.getAsBoolean()) {
        centered = false;
        drive.tankDrive(0.0, 0.0);
        return;
      }
      double left = leftSpeed.getAsDouble();
      double right = rightSpeed.getAsDouble();
      if (!valid(left) || !valid(right)) {
        centered = false;
        drive.tankDrive(0.0, 0.0);
        return;
      }
      if (!centered) {
        centered = Math.abs(left) <= DriveConstants.DEADBAND
            && Math.abs(right) <= DriveConstants.DEADBAND;
        drive.tankDrive(0.0, 0.0);
        return;
      }
      // 只讓 DifferentialDrive 套用一次死區、平方曲線與輸出上限。
      drive.tankDrive(left, right);
    } catch (RuntimeException failure) {
      disableDrive("tank drive: " + failure);
    }
  }

  private static boolean valid(double value) {
    return Double.isFinite(value) && Math.abs(value) <= 1.0;
  }

  private void setMotor(SparkMax motor, double value) {
    // 若前一側回報錯誤，另一側也不可再送出非零輸出。
    motor.setThrottle(ready ? value : 0.0);
    var status = motor.getLastError();
    if (status != REVLibError.kOk && ready) {
      disableDrive((motor == leftMotor ? "left" : "right") + " throttle: " + status);
    }
  }

  private void disableDrive(String reason) {
    ready = false;
    System.err.println("Drive disabled: " + reason);
    stopAndReset();
  }

  private void stopAndReset() {
    centered = false;
    // 分別嘗試兩側，避免一側發生例外時漏掉另一側。
    stopOne(leftMotor, "left");
    stopOne(rightMotor, "right");
  }

  private void stopOne(SparkMax motor, String side) {
    if (motor == null) {
      return;
    }
    try {
      motor.stopMotor();
      var status = motor.getLastError();
      if (status != REVLibError.kOk) {
        ready = false;
        System.err.println("Drive stop failed: " + side + " " + status);
      }
    } catch (RuntimeException failure) {
      ready = false;
      System.err.println("Drive stop failed: " + side + " " + failure);
    }
  }
}