# Elevator checklist: competition robot

Use this to bring up a real elevator. The [recipe](ELEVATOR_RECIPE.md) teaches the ideas, and each step here links to the part that explains it. Both use the same code.

**Rule:** don't start a step until the one before it passes. This checklist has not been run on a real robot yet, so adjust the pass values to suit yours.

**Different robot code?** The steps still apply, but the names, units and signs may not. For the BunnyBots 2026 robot, keep [these notes](TRIAL_BUNNYBOTS_2026.md) beside you.

Robot: ______________  Date: ______________  Who: ______________

## 1. Enter the real numbers

Everything goes in `ElevatorConstants.java`. [Why these matter](ELEVATOR_RECIPE.md#step-2-calculate-kg)

| Value | Ours | Where to get it |
| --- | --- | --- |
| Motor type, how many, and FOC or not | | See the notes below |
| Motor CAN ID | | Tuner |
| Gearing (motor turns per spool turn) | | Count teeth. Don't trust memory |
| Spool radius, including half the rope or belt thickness | | Calipers |
| Mass of everything that moves | | A scale, with the game piece mechanism attached |
| Travel. Set `MAX_HEIGHT` about 2 cm below the top stop | | Tape measure |

- **FOC:** it needs a Phoenix Pro license, which we don't have, so the code turns it off. If that changes, change `getKrakenX60` to `getKrakenX60Foc`, and set `withEnableFOC(true)` in both places in `Elevator.java`.
- **Two motors:** use `getKrakenX60(2)`. The code drives only one motor, so you must also add the second as a follower. Check its direction before the two are mechanically connected.
- **Cascade elevator:** the carriage moves farther than the rope. With two moving stages, double the spool radius. For kG, count the first moving stage at half its mass.

- [ ] **Pass:** two people checked every number separately.

## 2. Calculate the gains and try them in simulation

- [ ] Calculate kG, kV and kA. [How](ELEVATOR_RECIPE.md#step-2-calculate-kg)
- [ ] Gearing check: holding current (`kG / R`, per motor) is no more than about half of the full-speed `CURRENT_LIMIT`. If it's more, change the gearing. [Why](ELEVATOR_RECIPE.md#is-the-gearing-sensible)
- [ ] Run **Test Robot Code**. `MyGainsTest` passes.
- [ ] Run the simulator and move to every height.
- [ ] **Pass:** it reaches every height, and `Volts` stays under about 10. If not, lower the profile limits or change the gearing now, while it's cheap.

## 3. Before first power

- [ ] Kraken firmware is from the same year as the robot code's Phoenix 6, and the CAN ID is right.
- [ ] The rope or belt is tight and runs on the spool correctly. Nothing catches when you move the carriage by hand through its full travel.
- [ ] `CURRENT_LIMIT` is low for now: about twice the holding current from step 2.
- [ ] `CRUISE_VELOCITY = 0.3`, `ACCELERATION = 1`, and kV, kA, kS, kP and kD are 0. `KG` is your calculated value.
- [ ] The carriage is resting on the bottom stop **when the robot code starts**. That is how it finds zero.
- [ ] Hands are clear, and one person does nothing but watch, ready to disable.

## 4. Check direction and scale, disabled

Lift the carriage by hand. [Why](ELEVATOR_RECIPE.md#step-7-move-to-the-real-robot)

- [ ] `Height (m)` goes **up**. If it goes down, flip `CLOCKWISE_IS_UP`, and redeploy.
- [ ] Lift it exactly 0.50 m by tape measure.
- [ ] **Pass:** it reads between 0.49 and 0.51. If not, the gearing or spool radius is wrong. Fix that now, because every gain depends on it.

## 5. Refine kG in Phoenix Tuner

Restart the robot code with the carriage at the bottom. Enable in Teleoperated, and don't press any height buttons. Use voltage control in Tuner. [Details](ELEVATOR_RECIPE.md#step-3-check-the-directions-then-refine-kg)

- [ ] **Only one thing may command the motor.** Leave Tuner's control off, enable, and check that the motor voltage reads 0. If it doesn't, the robot code is driving it, so run Tuner's temporary diagnostic server in its place. [How](TRIAL_BUNNYBOTS_2026.md#fallback-the-temporary-server)
- [ ] Apply calculated kG + 0.3 V. It rises slowly. If friction holds it still, add 0.1 V at a time.
- [ ] Find the voltage where it just starts to creep **up**: ______ V
- [ ] Find the voltage where it just starts to creep **down**: ______ V
- [ ] kG is halfway between them. kS is half the difference, and always positive. If up is negative on your robot, kG is negative. Within 0.05 V is close enough, because kP covers the rest. [Why](ELEVATOR_RECIPE.md#experiment-how-close-does-kg-need-to-be)
- [ ] **Pass:** kG is within about 20% of your calculation. If not, find out why before going on.

## 6. Measure kV

[Why](ELEVATOR_RECIPE.md#step-4-find-kv-and-ka)

- [ ] From near the bottom, apply kG + kS + 0.5 V. Read the steady velocity, then stop well before the top.
- [ ] Do it again with kG + kS + 1.0 V.
- [ ] `kV = 0.5 / (velocity2 - velocity1)`
- [ ] **Pass:** kV is within about 20% of your calculation. Use the calculated kA.
- [ ] Put kG, kS, kV and kA in `ElevatorConstants.java`, and redeploy with the carriage at the bottom.

## 7. Slow moves with feedforward only

- [ ] Plot `Profile height (m)` and `Height (m)`. Move between all the heights.
- [ ] **Pass:** it follows the profile within about 5 cm, and nothing binds or slips.

## 8. Add feedback

[Why](ELEVATOR_RECIPE.md#step-5-add-a-little-feedback)

- [ ] Start with kP = 10. Double it until the error is small enough. If it shakes or overshoots, go back to half.
- [ ] Add a little kD only if it still overshoots.
- [ ] **Pass:** it stops within 1 cm of every height, five times in a row, with and without a game piece.
- [ ] Only if it fails **with** the game piece and raising kP makes it shake: use a second gain slot. Set `KG_GAME_PIECE`, and call `setHasGamePiece()` from your sensor. [How](ELEVATOR_RECIPE.md#experiment-carrying-a-game-piece)

If that passes, you're done tuning. [LQR](ELEVATOR_RECIPE.md#step-6-let-lqr-choose-kp-and-kd) is optional. It can suggest a starting kP and kD, but you don't need it.

## 9. Speed up

- [ ] Raise `CURRENT_LIMIT`, then `CRUISE_VELOCITY` and `ACCELERATION`, a little at a time.
- [ ] **Pass:** step 8 still passes at full speed, and also with a battery that isn't fresh. `Volts` never sits flat at its maximum.

## 10. Record it

- [ ] Final values are in `ElevatorConstants.java`, not only in Tuner. The code overwrites Tuner's gains.
- [ ] Restart the robot and run every height once more.
- [ ] Commit the code.

| Gain | Calculated | Final |
| --- | --- | --- |
| kG | | |
| kS | not calculated | |
| kV | | |
| kA | | |
| kP | not calculated | |
| kD | not calculated | |

## In the pit

| Symptom | Check first |
| --- | --- |
| Every height is wrong by the same amount | It wasn't at the bottom when the code started. Lower it, and restart the code |
| Error grows with height | Rope slipping or stacking on the spool, or a gearing change |
| Sinks slowly after arriving | kG too low, or something heavier was added |
| Now stops low, but used to be fine | More mass, more friction or a weak battery. Look for a mechanical cause before retuning |
| Trails the profile on every move | kV too low, or something is binding |
| Trails only on fast moves | Voltage or current limit reached. Slow the profile down |
| Shakes at the top | kP too high, or loose rope, belt or frame |
| Drifts up or down when it should hold, after a repair or an upgrade | kG is out of date. Measure it again (step 5) |
| Overshoots | kP too high, or acceleration too high |
| Doesn't move at all | Wrong CAN ID, breaker, a soft limit, or `Height (m)` isn't what you think it is |
| Runs the wrong way | **Disable.** Go back to step 4 |

**If the mechanism changed,** don't tune around it:

- **Mass, gearing or spool:** go back to step 1.
- **Rope path, bearings, guides or added parts:** measure kG and kS again (step 5). Less friction changes them too, so do this after an improvement as well as after a repair.
