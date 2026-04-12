package teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;


@Config
public class Intake extends SubsystemBase {
    // --- Hardware ---
    private final Servo clawServo;      // open / close
    private final Servo armRotServo;    // rotate full arm (shoulder)
    private final Servo armRotServo2;    // rotate full arm (shoulder)

    // --- Claw positions ---
    public static double CLAW_OPEN  = 0.5;
    public static double CLAW_CLOSE = 0.3;


    // --- Arm positions ---
    public static double ARM_INIT    = 0.0;
    public static double ARM_PICKUP  = 0.4;
    public static double ARM_DEPOSIT = 0.8;

    public enum IntakeState {PICKUP, SERVE, IDLE}
    public enum ClawState {OPEN, CLOSE}

    private IntakeState currentIntakeState = IntakeState.IDLE;
    private ClawState currentClawState = ClawState.OPEN;

    /**
     * Constructs a new Intake subsystem.
     *
     * @param hwMap The hardware map from the OpMode.
     */
    public Intake(HardwareMap hwMap) {
        clawServo   = hwMap.get(Servo.class, "claw");
        armRotServo  = hwMap.get(Servo.class, "arm");
        armRotServo2  = hwMap.get(Servo.class, "arm2");

        //clawServo.setDirection(Servo.Direction.REVERSE);
        armRotServo2.setDirection(Servo.Direction.REVERSE);
        armRotServo.setDirection(Servo.Direction.REVERSE);
    }

    /**
     * The core logic loop, structured exactly like the Launcher.
     */
    void updateIntakeState() {

        switch (currentIntakeState) {
            case IDLE:
                armRotServo.setPosition(ARM_INIT);
                armRotServo2.setPosition(ARM_INIT);
                break;
            case PICKUP:
                armRotServo.setPosition(ARM_PICKUP);
                armRotServo2.setPosition(ARM_PICKUP);
                break;
            case SERVE:
                armRotServo.setPosition(ARM_DEPOSIT);
                armRotServo2.setPosition(ARM_DEPOSIT);
                break;
        }
    }

    void updateClawState() {

        switch (currentClawState) {
            case OPEN:
                clawServo.setPosition(CLAW_OPEN);
                break;
            case CLOSE:
                clawServo.setPosition(CLAW_CLOSE);
                break;
        }
    }

    public void setIntakeState(IntakeState state) {
        currentIntakeState = state;
    }

    public void setClawState(ClawState state) {
        currentClawState = state;
    }
    public void toggleClaw(){
        setClawState(currentClawState == ClawState.OPEN ? ClawState.CLOSE : ClawState.OPEN);
    }
    public void init(){
        setIntakeState(IntakeState.IDLE);
        setClawState(ClawState.OPEN);
    }
    public IntakeState getIntakeState() {
        return currentIntakeState;
    }
    public ClawState getClawState() {
        return currentClawState;
    }


    @Override
    public void periodic() {
        updateIntakeState();
        updateClawState();
    }
}