package teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;

@Config
@Autonomous(name = "Auto Simple")
public class AutoSimple extends CommandOpMode {

    private Intake intake;
    private Slides slides;
    private SequentialCommandGroup auto;

    private DcMotor frontLeft, frontRight, backLeft, backRight;

    public static double DRIVE_POWER = 0.5;
    public static long   FORWARD_MS  = 2000;
    public static long   STRAFE_MS   = 2000;

    @Override
    public void initialize() {
        super.reset();

        frontLeft  = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft   = hardwareMap.get(DcMotor.class, "backLeft");
        backRight  = hardwareMap.get(DcMotor.class, "backRight");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        intake = new Intake(hardwareMap);
        slides = new Slides(hardwareMap);
        register(intake, slides);

        intake.setClawState(Intake.ClawState.OPEN);
        slides.setSlideState(Slides.SlidesState.IDLE);
        intake.setIntakeState(Intake.IntakeState.IDLE);

        auto = new SequentialCommandGroup(
                // Drive forward 2m
                new InstantCommand(() -> driveForward(DRIVE_POWER)),
                new WaitCommand(FORWARD_MS),
                new InstantCommand(() -> stopMotors()),
                new WaitCommand(200),

                // Strafe right 2m
                new InstantCommand(() -> strafeRight(DRIVE_POWER)),
                new WaitCommand(STRAFE_MS),
                new InstantCommand(() -> stopMotors()),
                new WaitCommand(200),

                // Serve
                new InstantCommand(() -> {
                    slides.setSlideState(Slides.SlidesState.SERVE);
                    intake.setIntakeState(Intake.IntakeState.SERVE);
                }),
                new WaitCommand(500),
                new InstantCommand(() -> intake.setClawState(Intake.ClawState.OPEN)),
                new WaitCommand(500),

                // Return: strafe left 2m
                new InstantCommand(() -> strafeLeft(DRIVE_POWER)),
                new WaitCommand(STRAFE_MS),
                new InstantCommand(() -> stopMotors()),
                new WaitCommand(200),

                // Return: drive back 2m
                new InstantCommand(() -> driveBackward(DRIVE_POWER)),
                new WaitCommand(FORWARD_MS),
                new InstantCommand(() -> stopMotors()),

                // Idle
                new InstantCommand(() -> {
                    slides.setSlideState(Slides.SlidesState.IDLE);
                    intake.setIntakeState(Intake.IntakeState.IDLE);
                })
        );
    }

    @Override
    public void runOpMode() throws InterruptedException {
        initialize();
        waitForStart();
        schedule(auto);
        while (!isStopRequested() && opModeIsActive()) {
            run();
        }
        reset();
    }

    // Mecanum power matrix:
    //        FL    FR    BL    BR
    // fwd:   +     +     +     +
    // bwd:   -     -     -     -
    // str R: +     -     -     +
    // str L: -     +     +     -

    private void driveForward(double p) {
        frontLeft.setPower(p);  frontRight.setPower(p);
        backLeft.setPower(p);   backRight.setPower(p);
    }

    private void driveBackward(double p) {
        frontLeft.setPower(-p);  frontRight.setPower(-p);
        backLeft.setPower(-p);   backRight.setPower(-p);
    }

    private void strafeRight(double p) {
        frontLeft.setPower(p);   frontRight.setPower(-p);
        backLeft.setPower(-p);   backRight.setPower(p);
    }

    private void strafeLeft(double p) {
        frontLeft.setPower(-p);  frontRight.setPower(p);
        backLeft.setPower(p);    backRight.setPower(-p);
    }

    private void stopMotors() {
        frontLeft.setPower(0);  frontRight.setPower(0);
        backLeft.setPower(0);   backRight.setPower(0);
    }

    @Override
    public void run() {
        super.run();
        telemetry.update();
    }
}