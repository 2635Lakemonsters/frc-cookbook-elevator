# FRC cookbook: elevator

The first recipe in a planned cookbook that teaches FRC students to control mechanisms, working in simulation before real hardware. The arm is expected to follow, using the same structure.

- `docs/ELEVATOR_RECIPE.md`: the teaching track, a student lesson in simulation
- `docs/WORKSHEET.md`: a blank sheet for the recipe's calculations, predictions and results. Keep its given values and experiments matching the recipe, and never fill in answers
- `docs/COMPETITION_CHECKLIST.md`: the competition track, for bringing up a real robot. It uses the same code and the same order, and links to the recipe for explanations. Keep it to about two pages, and keep its links to recipe headings working
- `docs/TRIAL_BUNNYBOTS_2026.md`: notes for trying the checklist on an existing roboRIO robot, using Phoenix Tuner and its own 2026 code. Its step numbers must match the checklist. The expected answers are in `TRIAL_BUNNYBOTS_2026_MENTOR.md`, and must stay out of the student notes
- `docs/BUILD_GUIDE.md`: how to recreate the project from scratch, for teaching

**When code changes, update all three documents.** The recipe quotes gains and simulated results, so rerun the experiments if the mechanism, gains or simulation change.

## Who it is for

Students who know Java, Commands v2, Phoenix 6, Motion Magic, a constant gravity feedforward and hand-tuned PID. They do not know where kG, kV and kA come from, or state-space and LQR. Don't re-teach the basics. Introduce maths only when the mechanism needs it, in plain words before symbols.

Order of ideas: conventions, calculate kG, check directions using small voltages either side of kG, refine kG by hand, then kV and kA, feedback, state-space and LQR, hardware. Calculating kG first gives students a safe starting point for Phoenix Tuner, which they use on the real robot. Keep that order in other recipes.

## Versions

- WPILib 2027 beta, Java 25. Packages are `org.wpilib...`, not `edu.wpi.first...`. Many APIs differ from 2026, so check the installed sources in `C:\Users\Public\wpilib\2027` instead of relying on memory.
- **Commands v2** (`org.wpilib.command2`), chosen because the students know it. Don't add Commands v3.
- Phoenix 6 27 beta.

## Conventions

- Meters, m/s, kg, volts. Zero is the bottom hard stop. Up and positive voltage are positive.
- `SensorToMechanismRatio` makes the Talon report meters. Don't add other unit conversions.
- All mechanism numbers live in `ElevatorConstants`. The mechanism is made up; it is not the team's robot.
- `Elevator` is robot code and must not refer to simulation. `ElevatorSimulation` is the only simulation class.
- All gains in `ElevatorConstants` are 0 on purpose. The student finds them, and `MyGainsTest` checks them. Don't fill them in, print them, or put the answers in the recipe before the student needs them. The answers are in the build guide's mentor notes.
- Kt and R are not on motor data sheets. Derive them from stall torque and stall current at 12 V, and always say whether figures are with or without FOC. This project runs without FOC, because the team has no Phoenix Pro license. Pro features can still work in simulation, so keep `withEnableFOC(false)` on every control request that has it.
- Keep the code short and readable. It is teaching material.

## Commands

Set `JAVA_HOME` to `C:\Users\Public\wpilib\2027\jdk\25` first when using a terminal outside WPILib's VS Code.

- Build: `./gradlew build`
- Test: `./gradlew test`
- Simulate: `./gradlew run`, or **WPILib: Simulate Robot Code**

Close the simulator before building. The Phoenix simulation runs in real time, so tests can't fast-forward it, and only one `Elevator` can be active at a time.
