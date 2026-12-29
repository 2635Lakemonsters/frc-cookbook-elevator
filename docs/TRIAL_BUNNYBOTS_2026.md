# Trying the checklist on the BunnyBots 2026 robot

Use this next to the [competition checklist](COMPETITION_CHECKLIST.md). That robot has a roboRIO, and this project is for WPILib 2027, so **don't deploy this project to it, and don't change its code or firmware.** Everything is done in Phoenix Tuner. The team's own 2026 code stays on the robot.

Follow the checklist one step at a time. Where this page has a note for that step, the note wins. None of this has been tried on the robot yet.

## What is different

| | Checklist | This robot |
| --- | --- | --- |
| Up is | Positive | **Negative**, for volts, position and velocity in Tuner |
| Starts at | The bottom | **The top**, which reads about 0. Lower down reads higher |
| Position is in | Meters | Spool turns. One turn is about 5.19 in (0.132 m) |
| Gains go in | `ElevatorConstants.java` | Tuner's Configs tab, Slot 0 |
| Limits at the ends | In the Talon | **Only in the team's code. They don't stop a voltage sent from Tuner** |

So kG is negative. kS, kV, kA, kP and kD are still positive.

**Restarting the team's code puts its own gains back.** Write everything down as you go.

## Numbers from the team's code

| | |
| --- | --- |
| Elevator motor | One Kraken X60, CAN ID 12 |
| Gearing | 20 motor turns per spool turn |
| Spool diameter | 1.5 in. That gives 4.71 in per turn, but the code moves by a measured 5.19 in per turn. Step 4 checks which is right |
| Moving weight | 30 lb in the code, 25 lb in the CAD model. The model may leave out some parts, so weigh it |

**What moves the elevator** (left joystick):

| Control | Moves to |
| --- | --- |
| Button 8 | The top |
| Button 5 | 10 in below the top |
| Button 4 | 15 in below the top |
| Button 12 | 26 in below the top. **It moves the extender too** |
| Button 3 | 27 in below the top |
| Stick forward or back, past 10% | Up or down by hand. When you let go, the code keeps sending about -0.35 V |

## Make sure only Tuner commands the motor

The robot must be enabled while you use Tuner's control, so the team's code is running too. That's fine as long as it hasn't told the elevator to do anything. Phoenix keeps repeating the last request the code made, so one button press, or one nudge of the left stick, is enough to cause a conflict. Nothing in the code moves the elevator just because you enable.

1. In Tuner, back up the elevator motor's configs to a file. You'll restore them at the end.
2. Put the elevator at the top, where it normally starts, and turn the robot off and on. This sets the motor's zero and restarts the code. Have the extender in its normal starting position too, because the code zeros it at startup.
3. Plot the elevator's motor voltage in Tuner. Leave Tuner's own control **DISABLED**.
4. Enable in Teleoperated. **Touch nothing on the controllers, and keep clear of the extender.** The code powers the extender as soon as you enable.

- [ ] **Pass:** the motor voltage stays at 0 V. Now you can use Tuner's control.

**If it isn't 0,** the code is commanding the motor. Disable, and use the [fallback](#fallback-the-temporary-server).

**From here until step 7, don't touch the elevator buttons or the left stick.** If someone does, or the code restarts, do 2 to 4 again and enter your settings again.

## Step by step

**1. Real numbers.** Write them on paper. Use the team code's gear ratio and spool size, but check them. For the weight, let the rope go slack and lift the carriage with a hanging scale, if you have one. Otherwise use 25 lb, and write down that it's a guess. Use the motor figures **without FOC**, because the team has no Phoenix Pro license.

**2. Calculate.** Do it by hand, using the [recipe](ELEVATOR_RECIPE.md#step-2-calculate-kg). Skip the tests and the simulator. Then convert to this robot's units:

- kG: put a minus sign in front. The team's code uses -0.35.
- kV and kA: multiply by 0.132. kA comes out tiny, so leaving it at 0 is fine.

**3. Before first power.**

- Leave the firmware as it is.
- Check that the 0 V test passed, then disable. Don't turn the robot off or restart the code after this.
- In Tuner's Configs tab, check that `SensorToMechanismRatio` is still the team code's gear ratio, and that the motor is set to brake.
- With the robot disabled, move the carriage by hand. Write down the position at the top and at the bottom.
- In Tuner, turn on both soft limits. **Reverse** is the top: use the top reading plus 0.1. **Forward** is the bottom: use the bottom reading minus 0.1.
- In Tuner's control settings, leave `IgnoreSoftwareLimits` off, or the soft limits won't protect you. Turn `EnableFOC` off.
- Set Motion Magic cruise velocity to 2 and acceleration to 8. Set kS, kV, kA, kP and kD to 0, and kG to your calculated value.
- Leave the current limits at 40 A unless holding needs much less.

**4. Direction and scale.** The carriage starts at the top, so **lower** it by hand.

- Position in Tuner goes **up**. If not, stop and ask your mentor.
- Lower it exactly 10 in by tape measure. **Pass:** position changes by 1.89 to 1.97 turns, which is 9.8 to 10.2 in.

**5. Refine kG.** Do the 0 V test again first. When you send your first voltage, the plot should show the number you typed, and hold steady. If it jumps around, disable. Something else is commanding the motor.

- Lower the carriage to about the middle first.
- Start at your calculated kG. **More negative** goes up. **Less negative** goes down.
- kG is halfway between the two creep voltages, keeping the minus signs. kS is half the difference, written as a positive number. For example, creeping up at -0.60 V and down at -0.40 V gives kG = -0.50 and kS = 0.10. (These are made-up numbers.)

**6. Measure kV.** Start near the bottom. Apply `kG - kS - 1.0`, then `kG - kS - 2.0`. This gearing is slow, so these are bigger steps than the checklist uses. Velocity is negative both times. `kV = 1.0 / (the difference between the two speeds)`, as a positive number. Travel is only about 27 in, so be ready to stop. Enter the gains in Tuner.

**7. Slow moves.** Turn Tuner's control off, and leave it off from here on. Use buttons 5, 4 and 3, which will use the gains you set in Tuner. Skip button 8, because the soft limit stops the elevator just short of the top, and button 12, because it moves the extender. Plot position and closed-loop reference. **Pass:** they stay within 0.4 turns (2 in).

**8. Feedback.** Start with kP = 1.5, in volts per turn. The team's code uses kP = 20 and kD = 1.6, so you have something to compare with. **Pass:** it stops within 0.08 turns (0.4 in).

**9. Speed up.** Raise cruise velocity and acceleration in Tuner, a little at a time. Stop at a cruise velocity of about 4. The motor can only reach about 4.9 turns per second, so the 100 in the team's code is never reached. Leave the current limits alone.

**10. Record it.** Fill in the table on paper. Then put the robot back:

- [ ] Restore the configs you backed up, **so the soft limits and trial gains don't stay on the motor**.
- [ ] Turn the robot off and on with the elevator at the top. The team's code should start by itself. If it doesn't, deploy it again, unchanged.
- [ ] Check that the robot works as it did before.

## Fallback: the temporary server

Use this only if the 0 V test fails. Tuner can run a stand-in program from CTRE in place of the team's code, so none of the team's commands are sent.

1. Support or lower anything the team's code normally holds up.
2. With the robot disabled, connect Tuner to the roboRIO's address (`10.TE.AM.2`) and click **Run Temporary Diagnostic Server**. Then do the 0 V test again.
3. The height buttons won't work. For steps 7 to 9, look for Motion Magic in Tuner's control list. If it isn't there, stop after step 6 and go to step 10.

It lasts until the roboRIO restarts. The team's code should then start by itself. If it doesn't, deploy it again, unchanged. We haven't confirmed that the robot can be enabled with this server running.
