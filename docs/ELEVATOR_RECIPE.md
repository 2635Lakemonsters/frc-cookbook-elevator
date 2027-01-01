# Recipe: control an elevator

You already know how to configure a Talon FX, use Motion Magic, hold an elevator up with a constant, and tune PID by hand. This recipe shows where those numbers come from, so you can calculate most of them before the robot exists. For kG, the calculated value becomes your starting point, and you refine it by hand.

**This is how you learn to tune an elevator, not how you tune one on the day.** The recipe is slow on purpose: you predict, break things, and measure them again to see why each number is what it is.

Tuning a real robot is much shorter. You calculate what you can, check directions, measure a few values and tune the feedback, without the predictions and what-if experiments. That is the [competition checklist](COMPETITION_CHECKLIST.md). The safety checks stay.

Here you work in simulation first, and the last step moves to a real robot.

**The elevator (made up):** one Kraken X60, 6:1 gearing, a spool with a 1 inch radius, an 8 kg carriage and 1.25 m of travel. All of these are in [`ElevatorConstants.java`](../src/main/java/first/robot/constants/ElevatorConstants.java).

For each experiment, **write down your prediction before you run it.** A wrong prediction is where you learn something. Record them, and your calculated values, on the [worksheet](WORKSHEET.md).

## Start the simulator

1. In VS Code, press Ctrl+Shift+P, choose **WPILib: Simulate Robot Code**, and accept **Sim GUI**.
2. Drag **Keyboard 0** from System Joysticks onto **Joystick[0]**.
3. **Open the drawing.** The simulator doesn't show the elevator until you ask for it. In the menu bar at the top, choose **NetworkTables > Telemetry > Elevator > Drawing**. A window opens with a gray mast. The carriage is the orange line beside it, and it has no length when the elevator is at the bottom.
4. **Find the numbers.** Make the small **NetworkTables** window bigger and scroll down. Open `Telemetry > Elevator` for what the robot reports, and `Tunables > Elevator` for values you can change while it runs.
5. **Make a plot.** Choose **Plot > New Plot Window**, click **Add plot**, and drag `Profile height (m)` and `Height (m)` onto it from the NetworkTables window. Add a second plot for `Volts`.
6. In Robot State, choose **Teleoperated**, then **Enable**.
7. Click an empty part of the simulator window, then tap **X** (middle), **C** (top) or **Z** (bottom). You don't need to hold the key.

**Checkpoint:** a yellow box in the Joysticks window flashes when you press a key, and `Goal (m)` changes. **The elevator won't move yet.** Every gain starts at 0, and you're about to find them.

Changed tunables are lost when you restart. When you like a value, copy it into `ElevatorConstants.java`.

## Step 1: Choose your conventions

Make three decisions once, and use them everywhere:

| Decision | Here |
| --- | --- |
| Units | Meters, m/s, volts |
| Zero | Bottom hard stop |
| Positive direction | Up. Positive voltage moves the carriage up |

The Talon normally counts turns. One line in `Elevator.java` makes it count meters instead:

```java
config.Feedback.SensorToMechanismRatio = MOTOR_TURNS_PER_METER;
```

Every setpoint, gain and plot is now in meters, and there is only one conversion to get right. Phoenix and Tuner will still call the value "rotations". In this project, read that as meters.

## Step 2: Calculate kG

**kG** is the voltage that holds the carriage against gravity. It's the constant you already use. You usually find it in Phoenix Tuner, starting from a guess. This time, calculate it first, so you start close to the answer and are less likely to send the carriage into an end stop.

**1. How much force holds the carriage up?** `force = mass * 9.8`

**2. What is the motor like inside?** You need two values that the data sheet doesn't list. You can work them out from the ones it does:

| Kraken X60 at 12 V, without FOC | |
| --- | --- |
| Stall torque | 7.157 N·m |
| Stall current | 374.4 A |
| Free speed | 6065 RPM |

- **R, the resistance:** `R = 12 / stall current`. At stall the motor isn't turning, so it generates no voltage of its own. Resistance is the only thing limiting the current.
- **Kt, the torque per amp:** `Kt = stall torque / stall current`

**3. How much force does the motor make for each volt?** Each volt pushes `1 / R` amps through a motor that is holding still. Each amp makes `Kt` of torque. The gearing multiplies the torque, and the spool turns it into force:

```
newtons per volt = gearing * Kt / (R * spool radius)
```

For this elevator, the mass is 8 kg, the gearing is 6 and the spool radius is 0.0254 m.

**4. Divide:** `kG = force / newtons per volt`

<details>
<summary>Why does my data sheet have slightly different numbers?</summary>

The table uses the values built into this version of WPILib (`DCMotor.getKrakenX60`), which credits CTRE's motor testing. The simulator uses them too. [WCP's page](https://docs.wcproducts.com/welcome/electronics/kraken-x60/kraken-x60-motor/overview-and-features/motor-performance) lists 7.09 N·m, 366 A and 6000 RPM. That changes kG by about 1%, which doesn't matter.

**FOC does matter.** With FOC, WCP lists 9.37 N·m, 483 A and 5800 RPM, and kG comes out about 24% lower. Use the figures for the mode your robot runs in. This project runs without FOC, because FOC needs a Phoenix Pro license on the real robot.

</details>

Put your answer in `KG` in `ElevatorConstants.java`, then run **WPILib: Test Robot Code**. `MyGainsTest` says if it is too high or too low. It skips any gain that is still 0.

### Is the gearing sensible?

kG should be a small part of 12 V. Whatever holding uses up isn't available for moving. A large kG is a sign of too little gearing, and tuning won't fix that.

Current usually runs out before voltage does, so check it too:

```
holding current = kG / R      (for each motor)
```

Compare that with `CURRENT_LIMIT` in `ElevatorConstants.java`. As a suggested guide, holding should use **no more than about half the limit**. The rest is for speeding up and overcoming friction.

**Try it:** work out kG and the holding current for 3:1 and 12:1 gearing. More gearing makes holding easier, but it also lowers the top speed, as you'll see in step 4.

## Step 3: Check the directions, then refine kG

### Check the directions

Do this before using any feedback. If a direction is wrong, feedback pushes the elevator away from its target instead of toward it.

Start the simulator again, choose **Utility** in Robot State and enable. The motor now gets exactly the voltage in `Tunables > Elevator > Test volts`, with no feedforward and no PID. It is limited to 3 V either way.

Use your kG as the center, and go a little to each side. Do the rows in order:

| Test volts | The carriage should | `Height (m)` should |
| --- | --- | --- |
| kG + 0.3 | Rise slowly, about 7 cm/s | Increase |
| kG | Stop, or very nearly | Stay the same |
| kG - 0.3 | Sink slowly, about 7 cm/s | Decrease |

Let the first row lift the carriage to about the middle before moving on.

**Why start from kG?** Gravity is already cancelled, so a small change moves the carriage slowly in either direction. Without kG, 0.3 V wouldn't lift it at all.

If a row is wrong, stop and fix it. A simulation that is upside down will teach you the wrong gains.

### Refine kG

With the carriage near the middle, set `Test volts` to your kG and watch `Velocity (mps)`. If it is positive, lower the voltage by 0.01. If it is negative, raise it by 0.01. Stop at the voltage with the smallest velocity.

In simulation you'll barely need to change it, because the simulated elevator is built from the same numbers you used. A real one isn't, so practice on an elevator that doesn't match:

1. Set `Sim extra mass (kg)` to 1. At your kG, the carriage now sinks.
2. Raise the voltage in small steps until it holds still.
3. Use your new kG to work out the carriage's real mass. Run the calculation in step 2 backwards. Do you get 9 kg?
4. Set the extra mass back to 0.

**Optional: practice in Phoenix Tuner.** The simulated Talon can appear in Tuner X, so you can rehearse what you'll do on the robot. We haven't tried this part yet, so tell us how it goes.

1. With the simulator running, open the menu at Tuner X's upper left and pick **localhost** as the address. Look for Talon FX, ID 10.
2. In the simulator, choose **Teleoperated** and enable. Don't press Z, X or C. Don't use Utility mode, because there the robot code sends `Test volts` to the motor all the time.
3. In Tuner, open the Talon's controls, choose voltage control, switch DISABLED to ENABLED, and repeat the refinement above.

**Last check:** put your kG for the 8 kg carriage in the `kG` tunable. Lift the carriage, choose Teleoperated, enable, and press **X**. It should hold where it is. It doesn't go to the middle, because kG only holds. Nothing is asking it to move yet.

**Why does the carriage sink slowly when the robot is disabled, instead of dropping?** The falling carriage spins the motor, and a spinning motor generates a voltage that resists the motion. The Talon is in brake mode, so the motor slows the fall.

## Step 4: Find kV and kA

kG holds the carriage still. Two more numbers get it moving:

```
volts = kG + kV * velocity + kA * acceleration
```

- **kV** keeps it moving at a steady speed.
- **kA** speeds it up or slows it down.

### Measure kV

In Utility mode, start near the bottom and apply 2 V. Read `Velocity (mps)` once it is steady. Of those 2 V, kG is holding the carriage up, and the rest is making it move:

```
kV = (2 - kG) / velocity
```

### Calculate both

- `kV = 12 / top speed`, where top speed is how fast the carriage would move with the motor at its free speed. The free speed is in the table in step 2. Convert to turns per second, divide by the gearing, and multiply by the spool's circumference.
- `kA = mass / newtons per volt`. You have both numbers from step 2.

### Do the two values of kV agree?

The simulated elevator is built from the same numbers as your calculation, so apart from mistakes, the two should match almost exactly: **within 2%**.

- **They agree:** your gearing, spool, units and reading are right. Put the calculated kV and kA into `ElevatorConstants.java` and run the tests again. `MyGainsTest` allows 10%, so it only catches bigger mistakes.
- **They differ by more:** one of the two is wrong. Don't average them. Check these:
  - Did you read the velocity once it was steady, with `Sim extra mass (kg)` at 0?
  - Did you subtract your kG from the 2 V before dividing?
  - Is the free speed in turns per **second**, divided by the gearing, and multiplied by the spool's circumference?
  - Is your spool's **radius** in meters, not inches, and not the diameter?

**Why it matters:** a kV error becomes a voltage error of `kV error * velocity`. At this elevator's cruise speed of 1.5 m/s, 2% is only 0.13 V, but 10% is 0.67 V. With kP = 100, 0.67 V puts the carriage about 7 mm off during the move.

On a real elevator, friction and other losses widen the gap. [Step 7](#step-7-move-to-the-real-robot) says what to expect there.

**Compare with Tuner.** If you have measured kV in Tuner, it was probably in volts per motor turn per second. Divide your kV by `MOTOR_TURNS_PER_METER` (37.6) to compare. For a Kraken X60 without FOC, expect about 0.12. If yours is far off, suspect a wrong gear ratio, a units mistake, or a lot of friction.

### Experiment: no feedback at all

Leave `kP` and `kD` at 0. With kG, kV and kA set, choose Teleoperated and press **C**. Predict first: how close can it get with no PID?

Feedforward alone keeps the carriage within 1 or 2 cm of the profile for the whole move.

Then wait a minute. The carriage may slowly drift by a millimeter or two each second. Your kG isn't perfect, the Talon rounds its voltage slightly, and with no feedback nothing notices. Step 5 fixes that.

## Step 5: Add a little feedback

Motion Magic plans a path to the goal: speed up, cruise, slow down. At every moment it knows the height, velocity and acceleration it wants. Feedforward uses the plan to choose a voltage. Feedback fixes whatever is left over.

### Experiment: make PID do all the work

Set `kV` and `kA` to 0, keep `kG`, and turn up `kP`. These are simulated moves from bottom to top:

| Gains | Largest error during the move |
| --- | --- |
| kG, and kP = 20 | 32 cm |
| kG, and kP = 100 | 6 cm |
| kG, kV, kA, and kP = 0 | 1 to 2 cm |

Without kV, the only way to get voltage is to be behind. Cruising at 1.5 m/s needs `4.44 * 1.5 = 6.7 V`. With kP = 100, that takes `6.7 / 100 = 0.067 m` of error. **If your elevator always trails the profile, look at kV before raising kP.**

### Experiment: a model that is wrong

Put `kV` and `kA` back, set `kP` to 0, and set `Sim extra mass (kg)` to 2. Someone bolted on an intake and didn't tell you. Move to the top.

| kP | Where it ends up |
| --- | --- |
| 0 | 10 cm low after 3 s, and still sinking about 3 cm/s |
| 10 | 1.4 cm low |
| 40 | 0.4 cm low |

This is feedback's real job: correcting for what the model got wrong. The extra 2 kg needs 0.139 V more, so the carriage settles where `kP * error = 0.139 V`. Check that against the table.

You could keep raising kP. The better fix is to correct kG. (The table uses the calculated gains. Yours will differ a little if you rounded.)

### Experiment: how close does kG need to be?

Set the extra mass back to 0. Make `kG` 0.05 V too low on purpose, and move to the middle. Predict each row before you try it:

- With no feedback, the carriage drifts at `kG error / kV`.
- With feedback, it stops off target by `kG error / kP`.

| kP | With kG 0.05 V too low |
| --- | --- |
| 0 | Sinks about 1.3 cm/s, and never stops |
| 10 | Stops about 6 mm low |
| 20 | Stops about 3 mm low |
| 100 | Stops about 1 mm low |

(The simulation reads up to 1 mm lower than the formula. Even with a perfect kG it settles about half a millimeter low, because the Talon rounds its numbers.)

**Rule of thumb: get kG within 0.05 V, then stop.** Let kP handle the rest. That number suits this elevator. If your gearing is very different, work it out again from the two formulas above, using your own kV and kP. If you need to be more exact, the largest kG error you can live with is `kP * the position error you'll accept`.

A big kG error is different. Don't hide it with kP, because it means something in your model is wrong.

### Experiment: carrying a game piece

A game piece makes the carriage heavier, but only some of the time, so one kG can't be right for both. Suppose it weighs 1.6 kg, 20% of the carriage. How much extra voltage does it need? Work it out the way you did in step 2, and put it in `KG_GAME_PIECE`.

There are three ways to handle it:

- **A. Let kP do it.** Use the empty kG all the time.
- **B. Split the difference.** Use one kG, halfway between empty and loaded.
- **C. Use two gain slots.** The Talon stores up to three sets of gains, and each request says which set to use. Here slot 0 is for an empty carriage. Slot 1 is the same, plus `kG game piece`.

Set `kP` to 20 and `kD` to 0. Move to the middle, then try each one empty and loaded. To pick up the piece, set `Sim extra mass (kg)` to 1.6. For C, also press **V**, which switches slots. `Gain slot` shows which one is in use.

These are the simulated errors after it settles:

| | kP = 20, empty | kP = 20, loaded | kP = 100, empty | kP = 100, loaded |
| --- | --- | --- | --- | --- |
| A. Empty kG | 0.6 mm low | 6 mm low | 0.4 mm low | 1.5 mm low |
| B. Halfway kG | 2 mm high | 3 mm low | 0.1 mm high | 1 mm low |
| C. Two slots | 0.6 mm low | 0.5 mm low | 0.4 mm low | 0.4 mm low |

**Is it worth it?** Slots work, but look at the sizes. If kP is 100, they save about 1 mm, and an elevator rarely needs that. Letting kP do the work is a reasonable choice here, and halfway kG costs nothing. Slots are worth it when the load is heavy, when kP has to stay low because the elevator shakes, or when you need different kP and kD for each load.

Slots also need the robot to **know** whether it has the piece, usually from a sensor. Try C with the wrong slot: empty, but in slot 1. With kP = 20, it stops 5 mm high.

Look at `setHasGamePiece()` in `Elevator.java`. The Talon only learns about the new slot when the request is sent again, so changing the slot has to resend it.

**A simpler way when only kG changes:** add the extra volts to the request itself, and stay in slot 0:

```java
motor.setControl(moveRequest.withPosition(goal).withFeedForward(extraVolts));
```

In simulation this came within about half a millimeter of two slots at kP = 20. Like a slot change, it takes effect only when the request is sent.

## Step 6: Let LQR choose kP and kD

So far you have chosen kP and kD by trying values. This step calculates them from your model. It takes three ideas: a way of writing the model, what feedback looks like in it, and a way to score how well it does.

### The model, as two sentences

To predict what the elevator does next, you need two numbers: where it is (height) and how fast it is moving (velocity). Together they are called the **state**. **State-space** just means writing a model as "how does each number in the state change?"

1. **The height changes at a rate equal to the velocity.** That's what velocity means.
2. **The velocity changes at a rate equal to the acceleration.** Get that by solving the step 4 equation for acceleration:

```
acceleration = -(kV/kA) * velocity + (1/kA) * volts
```

Here `volts` means the voltage **on top of** the gravity voltage, `kG`. The feedforward cancels gravity, so the model can leave it out.

With this elevator's numbers, `kV/kA` is about 78 and `1/kA` is about 17.6:

- If the elevator is moving at 1 m/s with no extra voltage, it slows at 78 m/s every second. The motor itself acts as a brake.
- Each extra volt speeds it up by 17.6 m/s every second.

### The same thing in textbook symbols

You'll meet this notation in books and in WPILib's documentation. It says nothing new.

| Symbol | Say it | Means | Here |
| --- | --- | --- | --- |
| `x` | "x" | the state: a list of the two numbers | height and velocity |
| `ẋ` | "x dot" | how fast each of those is changing | velocity and acceleration |
| `u` | "u" | the input: what you control | volts, on top of gravity's share |
| `A` | | how the state changes on its own | |
| `B` | | what the input does to it | |

The two sentences become `ẋ = Ax + Bu`. Written out in full:

$$
\underbrace{\begin{bmatrix} \text{velocity} \cr \text{acceleration} \end{bmatrix}}_{\dot{x}} = \underbrace{\begin{bmatrix} 0 & 1 \cr 0 & -78 \end{bmatrix}}_{A} \underbrace{\begin{bmatrix} \text{height} \cr \text{velocity} \end{bmatrix}}_{x} + \underbrace{\begin{bmatrix} 0 \cr 17.6 \end{bmatrix}}_{B} \underbrace{\text{volts}}_{u}
$$

> **Where do 78 and 17.6 come from?** They are `kV/kA` and `1/kA` for this made-up elevator, rounded. They're here to show how the notation works. A different mechanism has different numbers, so check these against your own kV and kA from step 4.

The square brackets are **matrices**, which are just grids of numbers. To read this, take one row at a time: multiply each number in a row of `A` by the matching entry in `x`, add them up, then add that row of `B` times the volts. It gives back the two sentences:

| Row | Result | = from the height | + from the velocity | + from the volts |
| --- | --- | --- | --- | --- |
| Top | velocity | 0 × height | 1 × velocity | 0 × volts |
| Bottom | acceleration | 0 × height | −78 × velocity | 17.6 × volts |

### Feedback: the same kP and kD

The **error** is where you want to be minus where you are. There is one for each number in the state:

```
extra volts = kP * (height error) + kD * (velocity error)
```

That is the PD controller you already know. Textbooks call the pair `[kP kD]` by the name **K**, and write `u = K * error`.

### LQR: a way to choose K

LQR stands for "linear-quadratic regulator". The idea is to keep score. At every moment there are penalty points for being off target, and for using voltage. You choose what counts as "too much" of each:

```java
LQR_POSITION_ERROR = 0.05; // m
LQR_VELOCITY_ERROR = 1.0;  // m/s
LQR_VOLTS = 6.0;           // V
```

**Why penalize voltage?** Without that penalty, the best score would come from enormous gains, correcting every tiny error with all the voltage there is. A real elevator can't do that well. The battery only supplies about 12 V, and big gains also amplify sensor noise and react to backlash and flex, so the elevator shakes or buzzes. The voltage penalty is how you tell LQR to be gentle: a smaller `LQR_VOLTS` makes voltage more expensive, and gives lower gains.

**What voltage should you start with?** Use **6 V**, half the battery. The error limits come from what the elevator has to do, but this one comes from what the motor has to give. The feedforward already uses part of the 12 V to hold and move the elevator, so feedback can't count on all of it. Then adjust: if the real elevator shakes or buzzes, lower it. If it is steady but sloppy, raise it.

Each of those amounts is worth one penalty point. Twice as much is worth four, because the amounts are squared. LQR uses `A` and `B` to work out the K that gives the lowest total score over the whole move.

So you are saying "being 5 cm off is about as bad as using 6 V to fix it." The program prints the answer when it starts: **kP = 101.5, kD = 2.88**. As a sanity check, `6 V / 0.05 m = 120 V/m`, which is close.

### Experiment: LQR against your own tuning

1. Set `kP` and `kD` by hand until you're happy. Write them down.
2. Enter the LQR gains and compare, with 0 kg and then 2 kg of extra mass. With 2 kg extra, the simulated carriage stops about 1.5 mm low.
3. In `ElevatorConstants.java`, halve `LQR_POSITION_ERROR`. Predict what happens to kP, then restart. It goes from 101.5 to 196.
4. Halve `LQR_VOLTS` instead. kP drops to 56.

LQR didn't make tuning disappear. You now tune numbers that mean something. It is also only as good as the model, which is why it comes after you have checked kG, kV and kA.

## Step 7: Move to the real robot

This part has not been tested on hardware. The simulation leaves out friction, belt stretch, backlash, and the inertia of the motor and gears, so treat its gains as a starting point.

**Before enabling**

- Update every value in `ElevatorConstants.java` for your mechanism, including the motor ID.
- Rest the carriage on the bottom stop, then start the robot code. The code assumes it starts at zero. If it doesn't, every height and both soft limits are wrong.
- Lower `CRUISE_VELOCITY` to about 0.3 and `ACCELERATION` to about 1.
- Keep hands clear, and have someone ready to disable.
- Put the calculated kG in `ElevatorConstants.java`. Leave the other gains at 0 for now.

The [competition checklist](COMPETITION_CHECKLIST.md) has these steps in a form you can tick off, with a pass test for each.

**Then, in this order**

1. **Direction.** Check it by hand before using any voltage. With the robot disabled, lift the carriage by hand. `Height (m)` must increase. If it decreases, flip `CLOCKWISE_IS_UP`. The simulation can't catch this mistake, because it uses the same constant.
2. **Scale.** Move the carriage a distance you measured with a tape. If the reading is off, fix the gearing or spool radius.
3. **kG and kS, in Phoenix Tuner.** Restart the robot code with the carriage at the bottom, connect Tuner X, enable the robot in Teleoperated, and don't press any height buttons. Phoenix keeps repeating the last request the robot code made, which can compete with Tuner's. After a restart there isn't one yet. In Tuner, choose voltage control, start at your calculated kG, and go up and down in small steps, as in step 3.

   There is one difference from simulation. The simulation has no friction, so only one voltage holds the carriage still. On a real elevator, friction helps, and **a range of voltages** will hold it. Find both ends: the voltage where it just starts to creep up, and the one where it just starts to creep down. kG is halfway between them. **kS**, the friction voltage, is half the difference.

   If the result is far from your calculation, don't just accept it. Check the mass, the gearing and the units.

   Copy the final values into `ElevatorConstants.java`. The robot code sends all its gains to the Talon at startup and whenever a tunable changes, so gains typed only into Tuner will be overwritten.
4. **kV.** Friction would spoil the one-voltage method from step 4, so apply two upward voltages and read the steady velocity for each. `kV = (volts2 - volts1) / (velocity2 - velocity1)`. Expect the measured value to be a little higher than the calculated one, because the calculation leaves out losses in the motor and gearbox. Two voltages cancel friction that stays the same at any speed, but not losses that grow with speed. If it is within about 20% of your calculation, use the measured value. If not, check the gearing, the units and whether something is binding. WPILib's SysId tool is a more thorough way to measure these.
5. **Feedforward only.** Keep kP and kD at 0 and make a slow move. It should roughly follow the profile.
6. **Feedback.** Start at about a quarter of the LQR gains and work up. Stop when it is good enough.
7. **Speed.** Raise the profile limits a little at a time.

Write down the predicted and measured value for each gain. The differences tell you what your model is missing.

## What goes wrong

| What you see | Likely cause |
| --- | --- |
| Runs away from the target | Direction or a sign is wrong. Disable, and check step 3, or step 7.1 on a robot |
| Doesn't move at all | kV and kP are both 0. kG only holds |
| Trails the profile while moving, then catches up | kV too low |
| Leads the profile while moving | kV too high |
| Stops a little low, or a little high | kG too small, or too large |
| Slowly sinks after arriving | kG too small, with kP at 0 |
| Shakes or overshoots at the target | kP too high. In simulation this took kP = 4000. A real elevator will usually shake much sooner |
| Motor buzzes and `Volts` is jagged | kD too high. Try kD = 50 to see it |
| Falls behind only on fast moves, with `Volts` flat at 12 | The profile asks for too much. Top speed going up is `(12 - kG) / kV = 2.6 m/s`. Try `CRUISE_VELOCITY = 3` |
| Every height is off by the same amount | It wasn't at the bottom when the code started |
| Error grows with height | Wrong gearing or spool radius |

## Check yourself

1. The carriage mass doubles. Which of kG, kV and kA change?
2. You swap the 6:1 gearbox for 12:1. What happens to kG and kV?
3. Why does raising kP hide a wrong kG, but not fix it?

<details>
<summary>Answers</summary>

1. kG and kA double. kV stays the same, because it depends only on the motor, gearing and spool.
2. kG halves, because the motor has twice the leverage. kV doubles, because the motor must spin twice as fast.
3. There must still be some error for kP to produce the missing voltage. A bigger kP makes that error smaller, but never zero.

</details>
