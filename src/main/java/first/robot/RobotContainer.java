package first.robot;

import first.robot.constants.DriverConstants;
import first.robot.systems.DriveSubsystem;
import java.util.Objects;
import org.wpilib.command3.button.CommandGamepad;

/** 只建立一組底盤及手把。configureTeleop() 由 Teleop OpMode（例如 ExampleTeleop）呼叫。 */
public final class RobotContainer {
  private final DriveSubsystem driveSubsystem;
  private final CommandGamepad driverController;

  /** 預設駕駛指令是否已經綁定過，避免每次進入 Teleop 都重複建立。 */
  private boolean teleopConfigured;

  /** Robot 已有手把時，優先使用下方可傳入既有手把的建構子。 */
  public RobotContainer() {
    this(new DriveSubsystem());
  }

  public RobotContainer(DriveSubsystem driveSubsystem) {
    this(driveSubsystem, new CommandGamepad(DriverConstants.DRIVER_CONTROLLER_PORT));
  }

  public RobotContainer(DriveSubsystem driveSubsystem, CommandGamepad driverController) {
    this.driveSubsystem = Objects.requireNonNull(driveSubsystem);
    this.driverController = Objects.requireNonNull(driverController);
  }

  /**
   * 每次進入 Teleop 時呼叫；實際只會綁定一次。
   * Y 軸向前為負，因此在這裡統一反號。
   */
  public void configureTeleop() {
    if (teleopConfigured) {
      return;
    }
    if (!driveSubsystem.isReady()) {
      // 底盤未啟用時直接說明原因，避免駕駛以為是手把或程式沒反應。
      System.err.println("Teleop drive not bound: DriveSubsystem is not ready");
      return;
    }
    driveSubsystem.setDefaultCommand(
        driveSubsystem.tankDriveCommand(
            driverController.getHID()::isConnected,
            () -> -driverController.getLeftY(),
            () -> -driverController.getRightY()));
    teleopConfigured = true;
  }
}