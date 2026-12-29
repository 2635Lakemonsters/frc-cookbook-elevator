package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.simulation.ElevatorSim;

/** Checks the calculated numbers against WPILib's elevator physics. No motor controller involved. */
class ElevatorModelTest {
  private final ElevatorModel model =
      new ElevatorModel(MOTOR, GEARING, CARRIAGE_MASS, SPOOL_RADIUS);

  @BeforeAll
  static void startHal() {
    HAL.initialize();
  }

  /** Applies a constant voltage for one second, starting at mid height, and returns the velocity. */
  private double velocityAfterOneSecond(double volts) {
    var sim =
        new ElevatorSim(
            MOTOR, GEARING, CARRIAGE_MASS, SPOOL_RADIUS, MIN_HEIGHT, MAX_HEIGHT, true, 0.6);
    sim.setInputVoltage(volts);
    for (int i = 0; i < 200; i++) {
      sim.update(0.005);
    }
    return sim.getVelocity();
  }

  @Test
  void fallsAtZeroVolts() {
    assertTrue(velocityAfterOneSecond(0.0) < -0.05);
  }

  @Test
  void holdsStillAtKg() {
    assertEquals(0.0, velocityAfterOneSecond(model.kG), 0.001);
  }

  @Test
  void positiveVoltageMovesUpAtTheSpeedKvPredicts() {
    assertEquals(0.4, velocityAfterOneSecond(model.kG + model.kV * 0.4), 0.005);
  }

  @Test
  void ourStateSpaceModelMatchesWpilib() {
    var wpilib =
        org.wpilib.math.system.Models.linearPositionFromPhysicalConstants(
            MOTOR, CARRIAGE_MASS, SPOOL_RADIUS, GEARING);
    assertTrue(model.stateSpace().getA().isEqual(wpilib.getA(), 1e-6));
    assertTrue(model.stateSpace().getB().isEqual(wpilib.getB(), 1e-6));
  }
}
