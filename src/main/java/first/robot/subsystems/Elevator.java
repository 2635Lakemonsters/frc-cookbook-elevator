package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;
import com.ctre.phoenix6.configs.SlotConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.smartdashboard.Mechanism2d;
import org.wpilib.smartdashboard.MechanismLigament2d;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Voltage;
import org.wpilib.util.Color;
import org.wpilib.util.Color8Bit;

/** The elevator. This is the code that runs on the robot; it does not know about simulation. */
public class Elevator extends SubsystemBase implements AutoCloseable {
  final TalonFX motor = new TalonFX(MOTOR_ID, new CANBus());

  // FOC is off so the motor matches DCMotor.getKrakenX60 in the model.
  private final MotionMagicVoltage moveRequest = new MotionMagicVoltage(0).withEnableFOC(false);
  private final VoltageOut voltsRequest = new VoltageOut(0).withEnableFOC(false);

  // SensorToMechanismRatio (below) makes the Talon count meters. Phoenix still calls them
  // "rotations", so everywhere it says rotations, read meters.
  private final StatusSignal<Angle> height = motor.getPosition(false);
  private final StatusSignal<AngularVelocity> velocity = motor.getVelocity(false);
  private final StatusSignal<Voltage> volts = motor.getMotorVoltage(false);
  private final StatusSignal<Double> profileHeight = motor.getClosedLoopReference(false);
  private final StatusSignal<Double> profileVelocity = motor.getClosedLoopReferenceSlope(false);

  // Gains you can change while the program runs.
  private final TunableDouble kG = Tunables.addDouble("Elevator/kG", KG);
  private final TunableDouble kV = Tunables.addDouble("Elevator/kV", KV);
  private final TunableDouble kA = Tunables.addDouble("Elevator/kA", KA);
  private final TunableDouble kS = Tunables.addDouble("Elevator/kS", KS);
  private final TunableDouble kP = Tunables.addDouble("Elevator/kP", KP);
  private final TunableDouble kD = Tunables.addDouble("Elevator/kD", KD);
  private final TunableDouble kGGamePiece =
      Tunables.addDouble("Elevator/kG game piece", KG_GAME_PIECE);
  private final TunableDouble testVolts = Tunables.addDouble("Elevator/Test volts", 0.0);

  // Slot 0 is for an empty carriage. Slot 1 is the same, plus the extra kG for a game piece.
  private Slot0Configs emptyGains = readGains(0.0);
  private Slot1Configs loadedGains = readLoadedGains();

  private double goal = 0.0;

  private final Mechanism2d drawing = new Mechanism2d(1.0, 1.5);
  private final MechanismLigament2d carriage =
      drawing.getRoot("Base", 0.5, 0.0).append(new MechanismLigament2d("Carriage", 0.0, 90));

  public Elevator() {
    // A fixed gray mast, so the drawing isn't blank when the carriage is at the bottom.
    drawing
        .getRoot("Mast base", 0.4, 0.0)
        .append(new MechanismLigament2d("Mast", MAX_HEIGHT, 90, 4, new Color8Bit(Color.GRAY)));

    var config = new TalonFXConfiguration();
    config.Feedback.SensorToMechanismRatio = MOTOR_TURNS_PER_METER;
    config.MotorOutput.Inverted =
        CLOCKWISE_IS_UP
            ? InvertedValue.Clockwise_Positive
            : InvertedValue.CounterClockwise_Positive;
    config.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    config.Slot0 = emptyGains;
    config.Slot1 = loadedGains;
    config.MotionMagic.MotionMagicCruiseVelocity = CRUISE_VELOCITY;
    config.MotionMagic.MotionMagicAcceleration = ACCELERATION;

    config.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    config.SoftwareLimitSwitch.ForwardSoftLimitThreshold = MAX_HEIGHT;
    config.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    config.SoftwareLimitSwitch.ReverseSoftLimitThreshold = MIN_HEIGHT;
    config.CurrentLimits.StatorCurrentLimitEnable = true;
    config.CurrentLimits.StatorCurrentLimit = CURRENT_LIMIT;

    StatusCode status = motor.getConfigurator().apply(config);
    if (!status.isOK()) {
      System.err.println("Elevator motor configuration failed: " + status);
    }

    // The carriage must be resting on the bottom hard stop when the robot code starts.
    motor.setPosition(0.0);

    BaseStatusSignal.setUpdateFrequencyForAll(
        100, height, velocity, volts, profileHeight, profileVelocity);

    // For step 6 of the recipe.
    var lqr =
        new ElevatorModel(MOTOR, GEARING, CARRIAGE_MASS, SPOOL_RADIUS)
            .lqr(LQR_POSITION_ERROR, LQR_VELOCITY_ERROR, LQR_VOLTS, 0.005);
    System.out.printf("LQR suggests: kP = %.1f V/m, kD = %.2f V/(m/s)%n", lqr.kP(), lqr.kD());
  }

  /** Moves to a height, then finishes. The Talon keeps holding the height afterwards. */
  public Command moveTo(double meters) {
    return run(() -> setGoal(meters)).until(this::atGoal).withName("Elevator to " + meters + " m");
  }

  /** Applies the "Test volts" value (3 V at most), with no feedforward or feedback. */
  public Command applyTestVolts() {
    return runEnd(() -> setVolts(Math.clamp(testVolts.get(), -3.0, 3.0)), this::stop)
        .withName("Elevator test volts");
  }

  /** Switches between the empty and loaded gains. It doesn't interrupt a move. */
  public Command toggleGamePiece() {
    return Commands.runOnce(() -> setHasGamePiece(!hasGamePiece()));
  }

  /**
   * Forgets the last request. Without this, the Talon would carry on with its old request as soon
   * as the robot is enabled again.
   */
  public void stop() {
    motor.stopMotor();
  }

  public void setGoal(double meters) {
    goal = Math.clamp(meters, MIN_HEIGHT, MAX_HEIGHT);
    motor.setControl(moveRequest.withPosition(goal));
  }

  /** Chooses the gain slot: 1 when carrying a game piece, 0 when empty. */
  public void setHasGamePiece(boolean hasGamePiece) {
    moveRequest.withSlot(hasGamePiece ? 1 : 0);
    // The Talon doesn't see the new slot until the request is sent again.
    if (motor.getAppliedControl() == moveRequest) {
      motor.setControl(moveRequest);
    }
  }

  public boolean hasGamePiece() {
    return moveRequest.Slot == 1;
  }

  public void setVolts(double value) {
    motor.setControl(voltsRequest.withOutput(value));
  }

  public boolean atGoal() {
    return Math.abs(goal - getHeight()) < TOLERANCE;
  }

  /** Height in meters, as of the last {@link #periodic()}. */
  public double getHeight() {
    return height.getValueAsDouble();
  }

  /** Where the motion profile wants the carriage right now, in meters. */
  public double getProfileHeight() {
    return profileHeight.getValueAsDouble();
  }

  /** Reads the sensors, applies changed gains and publishes the plots. */
  @Override
  public void periodic() {
    BaseStatusSignal.refreshAll(height, velocity, volts, profileHeight, profileVelocity);

    var empty = readGains(0.0);
    if (!empty.serialize().equals(emptyGains.serialize())) {
      motor.getConfigurator().apply(empty);
      emptyGains = empty;
    }
    var loaded = readLoadedGains();
    if (!loaded.serialize().equals(loadedGains.serialize())) {
      motor.getConfigurator().apply(loaded);
      loadedGains = loaded;
    }

    Telemetry.log("Elevator/Goal (m)", goal);
    Telemetry.log("Elevator/Profile height (m)", getProfileHeight());
    Telemetry.log("Elevator/Height (m)", getHeight());
    Telemetry.log("Elevator/Error (m)", getProfileHeight() - getHeight());
    Telemetry.log("Elevator/Profile velocity (mps)", profileVelocity.getValueAsDouble());
    Telemetry.log("Elevator/Velocity (mps)", velocity.getValueAsDouble());
    Telemetry.log("Elevator/Volts", volts.getValueAsDouble());
    Telemetry.log("Elevator/Gain slot", moveRequest.Slot);

    carriage.setLength(getHeight());
    Telemetry.log("Elevator/Drawing", drawing);
  }

  /** Replaces the tunable gains. The tests use this, so they work before you've found yours. */
  void setGains(double g, double v, double a, double p, double d) {
    kG.set(g);
    kV.set(v);
    kA.set(a);
    kP.set(p);
    kD.set(d);
  }

  private Slot0Configs readGains(double extraKG) {
    return new Slot0Configs()
        .withGravityType(GravityTypeValue.Elevator_Static)
        .withKG(kG.get() + extraKG)
        .withKV(kV.get())
        .withKA(kA.get())
        .withKS(kS.get())
        .withKP(kP.get())
        .withKD(kD.get());
  }

  private Slot1Configs readLoadedGains() {
    return Slot1Configs.from(SlotConfigs.from(readGains(kGGamePiece.get())));
  }

  @Override
  public void close() {
    motor.close();
  }
}
