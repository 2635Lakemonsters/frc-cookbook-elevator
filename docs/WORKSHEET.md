# Worksheet: control an elevator

Fill this in as you work through [the recipe](ELEVATOR_RECIPE.md), so your numbers are in one place. Write each prediction **before** you run it. Include units. Write results to three significant figures, but keep all the digits in your calculator for the next step.

Name: ______________________    Date: ______________

## Given

| Quantity | Value |
| --- | --- |
| Carriage mass | 8 kg |
| Gearing | 6 : 1 |
| Spool radius | 0.0254 m |
| Game piece | 1.6 kg |
| Stall torque (12 V, no FOC) | 7.157 N·m |
| Stall current | 374.4 A |
| Free speed | 6065 RPM |
| Current limit | 80 A |

## Calculate

In **Your calculation**, write the formula with your numbers in it. In **Result**, write what you get, with its unit.

| Quantity | Your calculation | Result |
| --- | --- | --- |
| R = 12 / stall current | | |
| Kt = stall torque / stall current | | |
| Force to hold the carriage | | |
| Newtons per volt | | |
| **kG** | | |
| Holding current = kG / R | | |
| Top speed (m/s) | | |
| **kV** = 12 / top speed | | |
| **kA** = mass / newtons per volt | | |
| **kG for the game piece** (extra volts) | | |

## Measure

| Quantity | Value |
| --- | --- |
| kG after refining | |
| kG with 1 kg extra mass | |
| Carriage mass, worked back from that kG | |
| Steady velocity with 2 V | |
| kV = (2 − kG) / velocity | |

## Experiments

| Step | Experiment | Predicted | Actual |
| --- | --- | --- | --- |
| 4 | No feedback: final height after a move to the top | | |
| 5 | No kV or kA, kP = 20: largest error during the move | | |
| 5 | No kV or kA, kP = 100: largest error during the move | | |
| 5 | 2 kg extra mass, kP = 0: what happens at the top | | |
| 5 | 2 kg extra mass, kP = 10: error at the top | | |
| 5 | kG 0.05 V low, kP = 20: error at the middle | | |
| 5 | Game piece, empty gains, kP = 20: error | | |
| 5 | Game piece, loaded slot, kP = 20: error | | |
| 5 | Empty, but in the loaded slot, kP = 20: error | | |

## Feedback gains

| | kP | kD | What you noticed |
| --- | --- | --- | --- |
| Tuned by hand | | | |
| LQR | | | |
| LQR with half the position error | | | |
| LQR with half the volts | | | |

## Final values for `ElevatorConstants.java`

| KG | KV | KA | KP | KD | KG_GAME_PIECE |
| --- | --- | --- | --- | --- | --- |
| | | | | | |
