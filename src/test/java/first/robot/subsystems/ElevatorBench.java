package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;

import com.ctre.phoenix6.controls.NeutralOut;
import com.ctre.phoenix6.unmanaged.Unmanaged;
import java.util.function.Consumer;
import org.wpilib.backend.NetworkTablesTunableBackend;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.hardware.hal.RobotMode;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.simulation.DriverStationSim;
import org.wpilib.telemetry.DiscardTelemetryBackend;
import org.wpilib.telemetry.TelemetryRegistry;
import org.wpilib.tunable.TunableRegistry;
import org.wpilib.tunable.Tunables;

/** Runs the real Elevator code against the simulated elevator, without the simulator window. */
class ElevatorBench implements AutoCloseable {
  final Elevator elevator;
  final ElevatorSimulation simulation;

  ElevatorBench() {
    HAL.initialize();
    DriverStationSim.setDsAttached(true);
    DriverStationSim.setRobotMode(RobotMode.TELEOPERATED);
    DriverStationSim.setEnabled(true);
    DriverStationSim.notifyNewData();
    TunableRegistry.registerBackend(
        "", new NetworkTablesTunableBackend(NetworkTableInstance.getDefault(), "/Tunables"));
    TelemetryRegistry.registerBackend("", new DiscardTelemetryBackend());

    // The simulated Talon outlives each test, so forget where the last test left it.
    elevator = new Elevator();
    elevator.motor.setControl(new NeutralOut());
    var model = new ElevatorModel(MOTOR, GEARING, CARRIAGE_MASS, SPOOL_RADIUS);
    elevator.setGains(model.kG, model.kV, model.kA, 0.0, 0.0);
    simulation = new ElevatorSimulation(elevator);
    run(0.3, t -> {});
    elevator.motor.setPosition(0.0);
    run(0.3, t -> {});
  }

  /** Runs for some seconds. The Talon simulation runs in real time, so this does too. */
  void run(double seconds, Consumer<Double> every20ms) {
    long start = System.nanoTime();
    int steps = (int) Math.round(seconds / ElevatorSimulation.PERIOD);
    for (int i = 0; i < steps; i++) {
      long due = start + (long) (i * ElevatorSimulation.PERIOD * 1e9);
      while (System.nanoTime() < due) {
        Thread.onSpinWait();
      }
      Unmanaged.feedEnable(100);
      simulation.update();
      if (i % 4 == 0) {
        elevator.periodic();
        every20ms.accept(i * ElevatorSimulation.PERIOD);
      }
    }
  }

  @Override
  public void close() {
    elevator.close();
    for (String name :
        new String[] {
          "kG", "kG game piece", "kV", "kA", "kS", "kP", "kD", "Test volts", "Sim extra mass (kg)"
        }) {
      Tunables.remove("Elevator/" + name);
    }
  }
}
