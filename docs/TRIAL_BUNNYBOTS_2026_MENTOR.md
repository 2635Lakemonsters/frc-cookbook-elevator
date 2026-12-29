# Mentor notes for the BunnyBots 2026 trial

**Don't give this page to the student.** It has the expected answers. The student uses the [trial notes](TRIAL_BUNNYBOTS_2026.md) and the [checklist](COMPETITION_CHECKLIST.md).

## First things on the day

Nobody can try anything on the robot beforehand, so do these before the student starts:

1. Check that the robot works normally with the code that's on it.
2. Do the [0 V test](TRIAL_BUNNYBOTS_2026.md#make-sure-only-tuner-commands-the-motor). If it fails, sort out the fallback now.
3. Find a hanging scale for the carriage and a cone, a tape measure and calipers for the spool.

Then watch without helping, unless something is unsafe. Write down each place where the student hesitates, asks, or skips something. Those are the parts of the checklist to fix.

## Expected answers

These are calculated, not measured:

| | Calculated | In the team's code |
| --- | --- | --- |
| kG at 25 lb (CAD) | -0.18 to -0.20 V | -0.35 |
| kG at 30 lb (code) | -0.21 to -0.23 V | -0.35 |
| kV | 2.4 V per turn per second | 0 |
| kA | 0.003 | 0 |

The smaller kG in each pair uses the 1.5 in spool. The larger one uses the measured 5.19 in per turn.

## Why the code may say -0.35

When the elevator was first tested, the rope turned around at the top over a fixed, printed PETG and PTFE guide with very high friction. It broke, and was replaced by PA-CF rollers with bearings. kG probably wasn't measured again.

If -0.35 V was where it just started to rise with the old guide, it included that friction. The numbers fit: a rope over a fixed half-turn guide needs a friction coefficient of about 0.2 to turn 25 lb into -0.35 V, which is believable for that guide. That makes friction plausible, not proven.

**What step 5 should show**

| Result | Likely meaning |
| --- | --- |
| kG near -0.2, small kS | The old friction is gone, and the CAD weight is about right |
| kG near -0.2, large kS | There is still a lot of friction |
| kG well past -0.23 | It weighs more than 30 lb |

If friction is now low, -0.35 V is more than enough to hold the elevator, so **it may creep up by itself** after someone uses the left stick, at up to about 0.4 in per second. The height buttons would hide the error, because kP = 20 leaves it only about 0.04 in off. That may be why nobody noticed.

It's a good lesson: **measure kG again after any mechanical change.** The checklist ends with the same rule.

## The cone

One reseller lists an 18 in cone of this make at 3 lb. That adds only about 0.02 V to kG, less than the 0.05 V rule, so it doesn't need its own gain slot.
