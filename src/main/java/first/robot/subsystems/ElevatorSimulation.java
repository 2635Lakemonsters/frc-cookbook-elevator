package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;

import com.ctre.phoenix6.sim.ChassisReference;
import com.ctre.phoenix6.sim.TalonFXSimState;
import org.wpilib.simulation.ElevatorSim;
import org.wpilib.system.RobotController;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

/**
 * Pretends to be the real elevator. Only created in simulation.
 *
 * <p>Each step: read the Talon's voltage, work out how the carriage moves, then tell the Talon what
 * its sensor would have seen.
 */
public class ElevatorSimulation {
  /** Faster than the robot loop, because the real Talon also reacts faster than the robot loop. */
  public static final double PERIOD = 0.005; // s

  private final TalonFXSimState motor;

  /** Mass that the model does not know about, like a new intake nobody told you about. */
  private final TunableDouble extraMass = Tunables.addDouble("Elevator/Sim extra mass (kg)", 0.0);

  private double simulatedExtraMass = 0.0;
  private ElevatorSim physics = createPhysics(0.0, MIN_HEIGHT);

  public ElevatorSimulation(Elevator elevator) {
    motor = elevator.motor.getSimState();
    motor.Orientation =
        CLOCKWISE_IS_UP
            ? ChassisReference.Clockwise_Positive
            : ChassisReference.CounterClockwise_Positive;
  }

  /** Advances the physics by {@link #PERIOD}. */
  public void update() {
    if (extraMass.get() != simulatedExtraMass) {
      simulatedExtraMass = extraMass.get();
      physics = createPhysics(simulatedExtraMass, physics.getPosition());
    }

    motor.setSupplyVoltage(RobotController.getBatteryVoltage());
    physics.setInputVoltage(motor.getMotorVoltage());
    physics.update(PERIOD);

    // The Talon's sensor is on the motor, so convert carriage meters to motor turns.
    motor.setRawRotorPosition(physics.getPosition() * MOTOR_TURNS_PER_METER);
    motor.setRotorVelocity(physics.getVelocity() * MOTOR_TURNS_PER_METER);
  }

  /** The true height, which a real robot can never know exactly. */
  public double getTrueHeight() {
    return physics.getPosition();
  }

  private static ElevatorSim createPhysics(double extraMass, double startHeight) {
    double mass = Math.max(0.5, CARRIAGE_MASS + extraMass);
    return new ElevatorSim(
        MOTOR, GEARING, mass, SPOOL_RADIUS, MIN_HEIGHT, MAX_HEIGHT, true, startHeight);
  }
}
