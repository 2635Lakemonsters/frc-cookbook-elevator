# Build guide: recreate this project from scratch

This is for a mentor walking a student through the project, or a student working alone. Keep the finished project open in a second window as the answer key. The [recipe](ELEVATOR_RECIPE.md) explains the control ideas; this guide covers building the code.

Every stage ends with a checkpoint. Don't go on until it passes.

**Versions used:** WPILib 2027.1-1 beta, Phoenix 6 27.0.0-beta-1, Java 25 (included with WPILib), Commands v2. This is beta software, so names and menus may change before the season.

> **How the original was made:** it began as a Commands v3 project and was switched to v2, because the students already know v2. Start with v2, as below, and you skip that. To convert an existing v3 project, replace `vendordeps/CommandsV3.json` with `CommandsV2.json` and rewrite the subsystem and command code. A project can't contain both.

## Stage 1: Create the empty project

1. Install WPILib 2027, and open the VS Code that comes with it.
2. Press Ctrl+Shift+P and choose **WPILib: Create a new project**.
3. Choose **Template**, then **Java**, then **Command v2 Robot**. Choose a template and not an example, because an example brings code you'd have to remove.
4. Pick a folder, name the project `frc-cookbook-elevator`, enter your team number, and generate it.
5. Open the project when VS Code offers.

**Checkpoint:** `vendordeps` contains `CommandsV2.json`, and your code is in `src/main/java/first/robot`. If your package has another name, use it wherever this guide says `first.robot`.

## Stage 2: Add Phoenix 6

1. Connect to the internet.
2. Click the WPILib logo in the bar at the left of VS Code to open the Dependency Manager.
3. Find **CTRE-Phoenix (v6)** and click **Install**. Choose the regular version, not the replay one.
4. Run **WPILib: Build Robot Code**.

**Checkpoint:** `vendordeps` has a file starting with `Phoenix6-`, and the build ends with `BUILD SUCCESSFUL`.

## Stage 3: Run the empty robot

Run **WPILib: Simulate Robot Code** and accept **Sim GUI**.

**Checkpoint:** the simulator window opens and the time in the Timing window is counting. Close it before you change code. A running simulator won't pick up changes, and on Windows it can lock files and break the next build.

## Stage 4: Clear out the example code

1. Delete the `commands` folder, `subsystems/ExampleSubsystem.java` and `Constants.java`.
2. Replace `Robot.java` with this:

```java
package first.robot;

import org.wpilib.command2.CommandScheduler;
import org.wpilib.framework.TimedRobot;

public class Robot extends TimedRobot {
  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();
  }
}
```

**Checkpoint:** it builds.

## Stage 5: Describe the mechanism

Create `constants/ElevatorConstants.java` and `constants/DriverConstants.java`.

Before typing any numbers, agree on units, where zero is, and which way is positive. Write the answers in the comment at the top of the file.

**Ask the student:** how many times does the motor turn when the carriage rises 1 meter? (`6 / (2 * π * 0.0254) = 37.6`)

**Checkpoint:** it builds, and the student can say where each number would come from on a real robot.

## Stage 6: Calculate the model

1. Copy `subsystems/ElevatorModel.java` from the finished project. It is the answer key for the gains, so students shouldn't study it yet. In the recipe, they do the calculations themselves, starting with kG.
2. Leave every gain in `ElevatorConstants.java` at 0.
3. Create `src/test/java/first/robot/subsystems/ElevatorModelTest.java`. You'll need to make the folders.
4. Run **WPILib: Test Robot Code**.

**Checkpoint:** all four tests pass. They compare the model with WPILib's own elevator physics, before a motor controller is involved.

## Stage 7: Write the subsystem

Create `subsystems/Elevator.java`. Build it in this order:

1. The `TalonFX` and its configuration: ratio, direction, brake mode, soft limits, current limit.
2. `setGoal()`, `setVolts()` and `stop()`.
3. The status signals, and `periodic()` with its telemetry.
4. The tunable gains and `readGains()`.
5. The commands `moveTo()` and `applyTestVolts()`.
6. The second gain slot: `readLoadedGains()`, `setHasGamePiece()` and `toggleGamePiece()`. You can leave this until the game piece experiment in step 5 of the recipe.

This is the code that would run on the robot. It contains nothing about simulation.

**Ask the student:** what would happen without `stop()`? (The Talon remembers its last request. On the next enable, it would carry on with it.)

**Checkpoint:** it builds.

## Stage 8: Write the simulated elevator

Create `subsystems/ElevatorSimulation.java`. The heart of it is `update()`, which goes around a loop:

1. Ask the simulated Talon what voltage it is applying.
2. Give that voltage to WPILib's `ElevatorSim`, which works out the motion, including gravity.
3. Tell the Talon how far and how fast its motor turned.

**Ask the student:** why multiply by `MOTOR_TURNS_PER_METER` in part 3? (The Talon's sensor is on the motor, before the gearing.)

**Checkpoint:** it builds.

## Stage 9: Connect everything

Fill in `Robot.java`: create the elevator, bind the buttons, and create the simulation only when `isSimulation()` is true. The simulation runs every 5 ms instead of 20 ms, because a real Talon reacts faster than the robot loop.

Then add `ElevatorBench.java`, `ElevatorTest.java` and `MyGainsTest.java` to the test folder. `ElevatorBench` runs the subsystem against the simulation without the window. It is mostly plumbing, so copying it is fine. `MyGainsTest` checks the student's own gains.

**Checkpoint:** run the tests. Eight pass, in about ten seconds. The four in `MyGainsTest` are skipped, because the gains are still 0.

## Stage 10: Run it

Run **WPILib: Simulate Robot Code**. The terminal should show:

```
LQR suggests: kP = 101.5 V/m, kD = 2.88 V/(m/s)
```

Messages like `Default simulationPeriodic() method... Override me!` are harmless.

Follow **Start the simulator** in the [recipe](ELEVATOR_RECIPE.md) to connect the keyboard, open the elevator drawing and set up the plots. The drawing does not open by itself.

**Checkpoint:** in Utility mode, setting `Test volts` to 2 moves the carriage up. In Teleoperated, X, C and Z change `Goal (m)` but the carriage doesn't move, because every gain is still 0. Now start the recipe at step 1.

## Mentor notes: the answers

The recipe leaves these for the student to find. `MyGainsTest` accepts anything within 10%.

| Gain | Measured in simulation | Calculated |
| --- | --- | --- |
| R | | `12 / 374.4 = 0.0321 Ω` |
| Kt | | `7.157 / 374.4 = 0.0191 N·m/A` |
| Newtons per volt | | `6 * 0.0191 / (0.0321 * 0.0254) = 141` |
| kG | 0.55 or 0.56 V | `78.4 N / 141 N per volt = 0.556 V` |
| kV | 2 V gives 0.325 m/s, so `(2 - 0.55) / 0.325 = 4.5` | `12 / 2.69 = 4.46` (4.44 in the code, which allows for the motor's no-load current) |
| kA | | `8 / 141 = 0.0568` |

For the gearing check in step 2, with a current limit of 80 A:

| Gearing | kG | Holding current | Top speed going up, `(12 - kG) / kV` |
| --- | --- | --- | --- |
| 3:1 | 1.11 V | 35 A | 4.9 m/s |
| 6:1 | 0.556 V | 17 A | 2.6 m/s |
| 12:1 | 0.278 V | 9 A | 1.3 m/s |

With 1 kg of extra mass in step 3, kG should come out near 0.63 V (`9 * 9.8 / 141`).

For the game piece experiment in step 5, `KG_GAME_PIECE` is `1.6 * 9.8 / 141 = 0.111 V`, so the halfway kG is 0.612 V.

While refining kG for the 8 kg carriage, these are the simulated speeds:

| Test volts | 0 | 0.50 | 0.54 | 0.55 | 0.56 | 0.60 | 1 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Velocity (mm/s) | -125 | -13 | -4 | -1.5 | +0.6 | +10 | +100 |

## If you get stuck

| Problem | Try |
| --- | --- |
| Build can't delete or replace a file | Close the simulator and build again |
| Both Commands v2 and v3 error | Keep only one of the two files in `vendordeps` |
| Phoenix can't be found | Connect to the internet and build again |
| Code from an older season won't compile | 2027 renamed the packages: `edu.wpi.first...` is now `org.wpilib...` |
| A yellow box flashes, but nothing seems to move | The drawing isn't open. Choose **NetworkTables > Telemetry > Elevator > Drawing** |
| Keys do nothing, and no yellow box flashes | Check that Keyboard 0 is on Joystick[0], the robot is enabled in Teleoperated, and the simulator window is selected |
| X, C and Z do nothing, but Utility mode works | Expected until step 4 of the recipe, because kV and kP are 0 |
