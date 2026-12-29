package first.robot;

import static first.robot.constants.ElevatorConstants.*;

import first.robot.constants.DriverConstants;
import first.robot.subsystems.Elevator;
import first.robot.subsystems.ElevatorSimulation;
import org.wpilib.command2.CommandScheduler;
import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandGamepad;
import org.wpilib.command2.button.RobotModeTriggers;
import org.wpilib.framework.TimedRobot;

public class Robot extends TimedRobot {
  private final Elevator elevator = new Elevator();
  private final CommandGamepad driver =
      new CommandGamepad(DriverConstants.DRIVER_CONTROLLER_PORT);

  public Robot() {
    configureBindings();

    if (isSimulation()) {
      var simulation = new ElevatorSimulation(elevator);
      addPeriodic(simulation::update, ElevatorSimulation.PERIOD);
    }
  }

  private void configureBindings() {
    // Teleoperated: press a button to move to a height.
    driver.faceDown().onTrue(elevator.moveTo(BOTTOM)); // Keyboard 0: Z
    driver.faceRight().onTrue(elevator.moveTo(MIDDLE)); // Keyboard 0: X
    driver.faceLeft().onTrue(elevator.moveTo(TOP)); // Keyboard 0: C

    // Tell the elevator it has picked up, or dropped, a game piece.
    driver.faceUp().onTrue(elevator.toggleGamePiece()); // Keyboard 0: V

    // Utility: send a fixed voltage, to check the model before trusting any gains.
    RobotModeTriggers.utility().whileTrue(elevator.applyTestVolts());

    RobotModeTriggers.disabled()
        .onTrue(Commands.runOnce(elevator::stop, elevator).ignoringDisable(true));
  }

  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();
  }
}
