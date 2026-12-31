# FRC cookbook: elevator

A lesson and working code that teach FRC students to control an elevator, first in simulation and then on a real robot. It comes from FRC Team 2635, the Lake Monsters, and other teams are welcome to copy and change it.

Part of the [FRC cookbook](https://github.com/2635Lakemonsters/frc-cookbook), where you'll find all the recipes and the order to do them in.

It shows where kG, kV and kA come from, so you can calculate good starting values before the robot exists, and then moves on to feedback, state-space and LQR.

## Who it is for

Students who already know Java, Commands v2, Phoenix 6, Motion Magic and hand-tuned PID. It doesn't teach those basics.

## Where to start

| You want to | Read |
| --- | --- |
| Learn the ideas, in simulation | [The recipe](docs/ELEVATOR_RECIPE.md), with its [worksheet](docs/WORKSHEET.md) |
| Bring up a real elevator | [The competition checklist](docs/COMPETITION_CHECKLIST.md) |
| Rebuild the project from scratch | [The build guide](docs/BUILD_GUIDE.md) |

The `TRIAL_BUNNYBOTS_2026` notes in [docs](docs) are for trying the checklist on one of our own robots. They're only useful to other teams as an example of adapting it.

## What you need

- WPILib 2027 beta (2027.1-1), which includes Java 25
- Phoenix 6 27.0.0 beta

This is beta software, so names and menus may change. The code won't build with WPILib 2026. No robot and no Phoenix Pro license are needed for the simulation.

## Run it

1. Download or clone this repository, and open the folder in WPILib's VS Code.
2. Press Ctrl+Shift+P and choose **WPILib: Simulate Robot Code**.
3. Follow [Start the simulator](docs/ELEVATOR_RECIPE.md#start-the-simulator) in the recipe.

**The elevator won't move at first.** Every gain starts at 0 on purpose, and finding them is the lesson. Mentors can find the answers at the end of the build guide. Students: work them out before you look.

## Before you use it on a robot

- The elevator in the code is made up. Enter your own numbers in [ElevatorConstants.java](src/main/java/first/robot/constants/ElevatorConstants.java).
- The checklist has not yet been run on a real robot. Check each step against your own mechanism, and keep people clear of it.

## License

[MIT](LICENSE). The project started from a WPILib template, and [WPILib's license](WPILib-License.md) covers that code.
