package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Checks the robot code and the simulated Talon FX together. Takes a few seconds: it is real time. */
class ElevatorTest {
  @Test
  void positiveVoltageMovesUp() {
    try (var bench = new ElevatorBench()) {
      bench.elevator.setVolts(2.0);
      bench.run(1.0, t -> {});
      assertTrue(bench.simulation.getTrueHeight() > 0.2);
    }
  }

  @Test
  void talonMeasuresTheTrueHeightInMeters() {
    try (var bench = new ElevatorBench()) {
      bench.elevator.setGoal(MIDDLE);
      bench.run(2.0, t -> {});
      assertEquals(bench.simulation.getTrueHeight(), bench.elevator.getHeight(), 0.005);
    }
  }

  @Test
  void changesGainSlotWhileHoldingButNotAfterStop() {
    try (var bench = new ElevatorBench()) {
      bench.elevator.setGoal(MIDDLE);
      bench.run(0.3, t -> {});
      bench.elevator.setHasGamePiece(true);
      bench.run(0.3, t -> {});
      assertEquals(1, bench.elevator.motor.getClosedLoopSlot().refresh().getValue());

      bench.elevator.stop();
      bench.elevator.setHasGamePiece(false);
      assertEquals("NeutralOut", bench.elevator.motor.getAppliedControl().getName());
    }
  }

  @Test
  void reachesTheTopAndStaysInsideItsTravel() {
    try (var bench = new ElevatorBench()) {
      bench.elevator.setGoal(TOP);
      bench.run(2.5, t -> assertTrue(bench.simulation.getTrueHeight() < MAX_HEIGHT));
      assertEquals(TOP, bench.simulation.getTrueHeight(), TOLERANCE);
      assertTrue(bench.elevator.atGoal());
    }
  }
}
