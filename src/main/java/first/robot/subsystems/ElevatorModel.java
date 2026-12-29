package first.robot.subsystems;

import org.wpilib.math.controller.LinearQuadraticRegulator;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N2;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.LinearSystem;
import org.wpilib.math.system.Models;

/**
 * Predicts how the elevator behaves, using only its motor, gearing, mass and spool size.
 *
 * <p>The whole model is one line: {@code volts = kG + kV * velocity + kA * acceleration}
 *
 * <p>Spoiler: this does the calculations from steps 2 and 4 of the recipe. Try them yourself first.
 * The tests use this class to check your answers.
 */
public class ElevatorModel {
  private static final double GRAVITY = 9.8; // m/s^2, the same value ElevatorSim uses

  /** Volts to hold the carriage still. */
  public final double kG;

  /** Extra volts for each m/s of velocity. */
  public final double kV;

  /** Extra volts for each m/s^2 of acceleration. */
  public final double kA;

  public ElevatorModel(DCMotor motor, double gearing, double mass, double spoolRadius) {
    // WPILib gets these the way step 2 does: R = 12 V / stall current, Kt = stall torque / stall
    // current.
    // More volts -> more current -> more torque -> more force on the carriage.
    double newtonsPerVolt = gearing * motor.Kt / (motor.R * spoolRadius);

    kG = mass * GRAVITY / newtonsPerVolt; // force = m * g
    kA = mass / newtonsPerVolt; // force = m * a
    kV = gearing / (spoolRadius * motor.Kv); // cancels the voltage a spinning motor generates
  }

  /** Feedback gains: volts = kP * (position error) + kD * (velocity error). */
  public record FeedbackGains(double kP, double kD) {}

  /** The same model in the form WPILib calls "state-space". Gravity is left to kG. */
  public LinearSystem<N2, N1, N2> stateSpace() {
    return Models.linearPositionFromSysId(kV, kA);
  }

  /**
   * Lets LQR choose kP and kD.
   *
   * @param positionError acceptable position error, in meters
   * @param velocityError acceptable velocity error, in m/s
   * @param volts voltage we are willing to spend on correcting errors
   * @param loopSeconds how often the controller really sees new measurements
   */
  public FeedbackGains lqr(
      double positionError, double velocityError, double volts, double loopSeconds) {
    var lqr =
        new LinearQuadraticRegulator<N2, N1, N2>(
            stateSpace(),
            VecBuilder.fill(positionError, velocityError),
            VecBuilder.fill(volts),
            loopSeconds);
    return new FeedbackGains(lqr.getK().get(0, 0), lqr.getK().get(0, 1));
  }
}
