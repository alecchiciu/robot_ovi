    package teamcode;

    import com.pedropathing.follower.Follower;
    import com.pedropathing.geometry.BezierLine;
    import com.pedropathing.geometry.Pose;
    import com.pedropathing.paths.PathChain;
    import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
    import com.seattlesolvers.solverslib.command.CommandOpMode;
    import com.seattlesolvers.solverslib.command.InstantCommand;
    import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
    import com.seattlesolvers.solverslib.command.WaitCommand;
    import com.seattlesolvers.solverslib.command.WaitUntilCommand;
    import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

    @Autonomous(name = "Auto")
    public class Auto extends CommandOpMode {

        private Follower follower;
        private Intake intake;
        private Slides slides;

        // Pedro uses inches — 2 meters = ~78.74 inches
        private final Pose startPose   = new Pose(0, 0, Math.toRadians(90));

        private PathChain pathForward, pathRight, pathBackLeft, pathBackStart;

        public void buildPaths() {
            // Forward ~2 meters (Y axis in Pedro)
            pathForward = follower.pathBuilder()
                    .addPath(new BezierLine(new Pose(0, 0), new Pose(0, 78.74)))
                    .setConstantHeadingInterpolation(Math.toRadians(90))
                    .build();

            // Right ~2 meters (X axis in Pedro)
            pathRight = follower.pathBuilder()
                    .addPath(new BezierLine(new Pose(0, 78.74), new Pose(78.74, 78.74)))
                    .setConstantHeadingInterpolation(Math.toRadians(90))
                    .build();

            // Return: go back left
            pathBackLeft = follower.pathBuilder()
                    .addPath(new BezierLine(new Pose(78.74, 78.74), new Pose(0, 78.74)))
                    .setConstantHeadingInterpolation(Math.toRadians(90))
                    .build();

            // Return: go back to start
            pathBackStart = follower.pathBuilder()
                    .addPath(new BezierLine(new Pose(0, 78.74), new Pose(0, 0)))
                    .setConstantHeadingInterpolation(Math.toRadians(90))
                    .build();
        }

        @Override
        public void initialize() {
            super.reset();

            follower = teamcode.pedroPathing.Constants.createFollower(hardwareMap);
            follower.setStartingPose(startPose);
            slides = new Slides(hardwareMap);
            intake = new Intake(hardwareMap);
            register(intake, slides);
            buildPaths();
            //init systems
            intake.setClawState(Intake.ClawState.OPEN);
            slides.setSlideState(Slides.SlidesState.IDLE);
            intake.setIntakeState(Intake.IntakeState.IDLE);


            SequentialCommandGroup auto = new SequentialCommandGroup(
                    // Drive forward 2m
                    new FollowPathCommand(follower, pathForward),

                    // Drive right 2m
                    new FollowPathCommand(follower, pathRight),

                    // Serve (arm up + close claw)

                    new InstantCommand(() -> {
                        slides.setSlideState(Slides.SlidesState.IDLE);
                        intake.setIntakeState(Intake.IntakeState.IDLE);
                    }),
                    new WaitCommand(500), // wait for arm to reach position
                    new InstantCommand(() -> intake.setClawState(Intake.ClawState.OPEN)),
                    new WaitCommand(500), // wait for thingy to drop

                    // Return: left then back
                    new FollowPathCommand(follower, pathBackLeft),

                    new FollowPathCommand(follower, pathBackStart),

                    // Back to idle
                    new InstantCommand(() -> {
                        slides.setSlideState(Slides.SlidesState.IDLE);
                        intake.setIntakeState(Intake.IntakeState.IDLE);
                    })
            );

            schedule(auto);
        }

        @Override
        public void run() {
            super.run();
            follower.update();
            telemetry.addData("x", follower.getPose().getX());
            telemetry.addData("y", follower.getPose().getY());
            telemetry.addData("heading", Math.toDegrees(follower.getPose().getHeading()));
            telemetry.addData("busy", follower.isBusy());
            telemetry.update();
        }
    }