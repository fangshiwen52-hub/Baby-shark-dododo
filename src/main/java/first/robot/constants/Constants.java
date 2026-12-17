package first.robot.constants;
import org.wpilib.hardware.bus.CANPort;

public final class Constants {
  public static class OperatorConstants {
    // Xbox 手把在 Driver Station USB 清單裡的位置（第一個 = 0）
    public static final int DRIVER_CONTROLLER_PORT = 0;
  }

  public static class DriveConstants {
    // SPARK MAX 接在 SystemCore 的 CAN 埠 0
    public static final CANPort CAN_PORT = CANPort.CAN_S0;

    // 在 REV Hardware Client 查到的 CAN ID
    public static final int LEFT_MOTOR_ID = 2;
    public static final int RIGHT_MOTOR_ID = 1;

    // 兩邊馬達面對面裝，所以其中一邊要反轉，兩邊才會一起往前
    // 測試時哪一邊往後跑，就把那一邊的 true/false 換過來
    public static final boolean LEFT_INVERTED = false;
    public static final boolean RIGHT_INVERTED = true;

    // 電流上限（安培），保護馬達和保險絲，NEO 底盤常用 40A
    public static final int CURRENT_LIMIT_AMPS = 40;

    // 最大輸出比例。第一次測試先用 0.5（一半速度），確定沒問題再改成 1.0
    public static final double MAX_OUTPUT = 0.5;
  }
}
