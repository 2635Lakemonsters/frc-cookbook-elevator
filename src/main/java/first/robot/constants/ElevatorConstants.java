package first.robot.constants;

import org.wpilib.math.system.DCMotor;

/**
 * Every number that describes the elevator.
 *
 * <p>Conventions, used everywhere in this project:
 *
 * <ul>
 *   <li>Height is in meters, velocity in m/s, mass in kg.
 *   <li>Zero is the bottom hard stop.
 *   <li>Up is positive. Positive voltage moves the carriage up.
 * </ul>
 *
 * <p>The mechanism is made up. Search for TODO to find every value to replace with your own.
 */
public final class ElevatorConstants {
  // --- Hardware ---
  // TODO: your CAN ID.
  public static final int MOTOR_ID = 10;

  // TODO: check on your robot.
  /** True if the motor must turn clockwise to move the carriage up. Check this on the robot! */
  public static final boolean CLOCKWISE_IS_UP = false;

  // --- Mechanism: the numbers the model is calculated from ---
  // TODO: your motor type, how many, and FOC or not.
  /**
   * One Kraken X60, without FOC. WPILib uses these figures at 12 V: stall torque 7.157 N*m, stall
   * current 374.4 A, free speed 6065 RPM.
   */
  public static final DCMotor MOTOR = DCMotor.getKrakenX60(1);

  // TODO: your gear ratio.
  /** Motor turns per spool turn. */
  public static final double GEARING = 6.0;

  // TODO: measure your spool.
  /** 1 inch radius, in meters. */
  public static final double SPOOL_RADIUS = 0.0254;

  // TODO: weigh everything your motor lifts, or get it from CAD.
  /** Everything the motor lifts, in kg. */
  public static final double CARRIAGE_MASS = 8.0;

  // TODO: weigh your game piece.
  /** The game piece, in kg. Not part of CARRIAGE_MASS, because it comes and goes. */
  public static final double GAME_PIECE_MASS = 1.6;

  // TODO: your elevator's safe range of travel.
  public static final double MIN_HEIGHT = 0.0;
  public static final double MAX_HEIGHT = 1.25;

  /** Motor turns per meter of height. The only unit conversion in the project. */
  public static final double MOTOR_TURNS_PER_METER = GEARING / (2 * Math.PI * SPOOL_RADIUS);

  // TODO: choose a current limit for your robot.
  /** Limits the motor's torque, in amps (stator current). */
  public static final double CURRENT_LIMIT = 80;

  // --- Motion profile ---
  // TODO: how fast your elevator should move.
  public static final double CRUISE_VELOCITY = 1.5; // m/s
  public static final double ACCELERATION = 6.0; // m/s^2

  // --- Gains: all start at zero on purpose. You find each one in the recipe. ---
  // TODO: find these for your robot with the recipe. Leave them at 0 until then.
  public static final double KG = 0.0; // volts to hold the carriage still (steps 2 and 3)
  public static final double KV = 0.0; // volts per m/s (step 4)
  public static final double KA = 0.0; // volts per m/s^2 (step 4)
  public static final double KS = 0.0; // volts to overcome friction (step 7, real robot only)
  public static final double KP = 0.0; // volts per meter of error (steps 5 and 6)
  public static final double KD = 0.0; // volts per m/s of error (steps 5 and 6)

  /** Extra volts to hold the game piece (step 5). Slot 1 uses KG + KG_GAME_PIECE. */
  public static final double KG_GAME_PIECE = 0.0;

  // --- LQR: how much error, and how much voltage, is acceptable? ---
  public static final double LQR_POSITION_ERROR = 0.05; // m
  public static final double LQR_VELOCITY_ERROR = 1.0; // m/s
  public static final double LQR_VOLTS = 6.0; // V

  // --- Heights ---
  // TODO: your heights, and how close is close enough.
  public static final double BOTTOM = 0.05;
  public static final double MIDDLE = 0.60;
  public static final double TOP = 1.15;
  public static final double TOLERANCE = 0.02;

  private ElevatorConstants() {}
}
