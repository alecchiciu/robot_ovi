    package teamcode;


    import com.acmerobotics.dashboard.config.Config;
    import com.qualcomm.robotcore.hardware.HardwareMap;
    import com.qualcomm.robotcore.hardware.Servo;
    import com.seattlesolvers.solverslib.command.SubsystemBase;


    @Config
    public class Slides extends SubsystemBase {
        // --- Hardware ---
        private final Servo slideStanga;      // open / close
        private final Servo slideDreapta;    // rotate full arm (shoulder)

        // --- slides positions ---
        public static double SLIDES_DOWN = 0.05;
        public static double SLIDES_UP = 0.19;

        public enum SlidesState {
            SERVE,
            IDLE
        }

        private SlidesState currentSlidesState = SlidesState.IDLE;

        /**
         * Constructs a new Intake subsystem.
         *
         * @param hwMap The hardware map from the OpMode.
         */
        public Slides(HardwareMap hwMap) {
            slideStanga  = hwMap.get(Servo.class, "slideSpate");
            slideDreapta = hwMap.get(Servo.class, "slideFata");

            //slideDreapta.setDirection(Servo.Direction.REVERSE);
            //slideStanga.setDirection(Servo.Direction.REVERSE);
        }

        /**
         * The core logic loop, structured exactly like the Launcher.
         */
        void updateSlidesState() {

            switch (currentSlidesState) {
                case IDLE:
                    slideStanga.setPosition(SLIDES_DOWN);
                    slideDreapta.setPosition(SLIDES_DOWN);
                    break;
                case SERVE:
                    slideStanga.setPosition(SLIDES_UP);
                    slideDreapta.setPosition(SLIDES_UP);
                    break;
            }
        }

        public void setSlideState(SlidesState state) {
            currentSlidesState = state;
        }
        public SlidesState getSlidesState() {
            return currentSlidesState;
        }

        public void init(){
            setSlideState(SlidesState.IDLE);
        }

        @Override
        public void periodic() {
            updateSlidesState();
        }
    }