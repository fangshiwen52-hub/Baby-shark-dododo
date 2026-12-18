package first.robot.constants;

import org.wpilib.hardware.bus.CANPort;

/** 底盤設定。值來自實車確認；任一值不合理時 DriveSubsystem 不會建立馬達。 */
public final class DriveConstants {
  private DriveConstants() {}

  // SPARK MAX 接在 SystemCore 的 CAN bus 0
  public static final CANPort CAN_PORT = CANPort.CAN_S0;

  // 在 REV Hardware Client 查到的 CAN ID
  public static final int LEFT_MOTOR_ID = 2;
  public static final int RIGHT_MOTOR_ID = 1;

  // 兩邊馬達面對面裝，所以其中一邊要反轉，兩邊才會一起往前。
  // 測試時哪一邊往後跑，就把那一邊的 true/false 換過來。
  public static final boolean LEFT_INVERTED = false;
  public static final boolean RIGHT_INVERTED = true;

  // 電流上限（安培），保護馬達和保險絲，NEO 底盤常用 40A
  public static final int CURRENT_LIMIT_AMPS = 40;

  // 最大輸出比例。第一次測試建議先用 0.3，確定沒問題再調高
  public static final double MAX_OUTPUT = 0.5;

  // 手把回中範圍，可調整
  public static final double DEADBAND = 0.05;

  /** 檢查所有值都在合理範圍，否則 DriveSubsystem 不會啟動馬達。 */
  public static boolean isConfigured() {
    return CAN_PORT != null
        && LEFT_MOTOR_ID >= 0 && LEFT_MOTOR_ID <= 62
        && RIGHT_MOTOR_ID >= 0 && RIGHT_MOTOR_ID <= 62
        && LEFT_MOTOR_ID != RIGHT_MOTOR_ID
        && CURRENT_LIMIT_AMPS > 0
        && MAX_OUTPUT > 0.0 && MAX_OUTPUT <= 1.0
        && DEADBAND >= 0.0 && DEADBAND < 1.0;
  }
}