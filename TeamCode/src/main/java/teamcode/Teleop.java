package teamcode;

import com.pedropathing.follower.Follower;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

@TeleOp(name = "TeleOp Template", group = "Main")
public class Teleop extends CommandOpMode {

    GamepadEx controller1;
    Intake intake;
    Slides slides;
    Follower follower;

    @Override
    public void initialize() {
        controller1 = new GamepadEx(gamepad1);
        follower = teamcode.pedroPathing.Constants.createFollower(hardwareMap);
        follower.startTeleopDrive(true);  // puts follower in teleop mode

        slides = new Slides(hardwareMap);
        intake = new Intake(hardwareMap);
        register(intake, slides);

        controller1.getGamepadButton(GamepadKeys.Button.SQUARE)
                .whenPressed(new InstantCommand(() -> intake.setIntakeState(Intake.IntakeState.PICKUP)));
        controller1.getGamepadButton(GamepadKeys.Button.TRIANGLE)
                .whenPressed(new InstantCommand(() -> intake.setIntakeState(Intake.IntakeState.SERVE)));
        controller1.getGamepadButton(GamepadKeys.Button.CROSS)
                .whenPressed(new InstantCommand(() -> intake.toggleClaw()));

        // Bumpers = wrist
        controller1.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(new InstantCommand(() -> slides.setSlideState(Slides.SlidesState.IDLE)));
        controller1.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(new InstantCommand(() -> slides.setSlideState(Slides.SlidesState.SERVE)));

        intake.init();
        slides.init();
    }

    @Override
    public void run() {
        super.run();
        follower.update();
        follower.setTeleOpDrive(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x, true);

        // button debug
        telemetry.addData("CROSS", gamepad1.cross);
        telemetry.addData("SQUARE", gamepad1.square);
        telemetry.addData("TRIANGLE", gamepad1.triangle);
        telemetry.addData("DPAD UP", gamepad1.dpad_up);
        telemetry.addData("DPAD DOWN", gamepad1.dpad_down);
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", Math.toDegrees(follower.getPose().getHeading()));

        // subsystem state debug
        telemetry.addData("Intake State", intake.getIntakeState());
        //telemetry.addData("Claw State", intake.getCurrentClawState());
        telemetry.addData("Slides State", slides.getSlidesState());
        //telemetry.addData("arm pos", armRotServo.getPosition());
        //telemetry.addData("claw pos", clawServo.getPosition());


        telemetry.update();
    }

}