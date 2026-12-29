package first.robot.subsystems;

import static first.robot.constants.ElevatorConstants.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

/**
 * Checks the gains you put in ElevatorConstants. A gain that is still 0 is skipped.
 *
 * <p>If one is wrong, the message says whether it is too high or too low, but not the answer.
 */
class MyGainsTest {
  private static final double ALLOWED_ERROR = 0.10; // 10%

  private final ElevatorModel model =
      new ElevatorModel(MOTOR, GEARING, CARRIAGE_MASS, SPOOL_RADIUS);

  @Test
  void kG() {
    check("KG", KG, model.kG);
  }

  @Test
  void kV() {
    check("KV", KV, model.kV);
  }

  @Test
  void kA() {
    check("KA", KA, model.kA);
  }

  @Test
  void kGGamePiece() {
    check("KG_GAME_PIECE", KG_GAME_PIECE, model.kG * GAME_PIECE_MASS / CARRIAGE_MASS);
  }

  private static void check(String name, double yours, double calculated) {
    assumeTrue(yours != 0.0, name + " is still 0, so there is nothing to check yet");
    boolean close = Math.abs(yours - calculated) <= ALLOWED_ERROR * calculated;
    assertTrue(close, name + " = " + yours + " is too " + (yours > calculated ? "high" : "low"));
  }
}
