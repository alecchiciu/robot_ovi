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
    }

    @Override
    public void run() {
        super.run();
        follower.update();
        follower.setTeleOpDrive(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x, true);
        telemetry.update();
    }
}