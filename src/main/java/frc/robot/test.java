package frc.robot;
//import edu.wpi.first.wpilibj.TimedRobot;
//import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.XboxController;

public class test{

    private final XboxController m_controller = new XboxController(0);
        public static void main(String[] args) {}
        public void testing(){
            System.out.println("running");
          
            int dpadAngle = m_controller.getPOV(0);
            if (dpadAngle == 0) {
                System.out.println("up");
            } else if (dpadAngle == 180) {
                System.out.println("down");
                System.exit(0);
            } else if (dpadAngle == 90) {
                System.out.println("right");
            } else if (dpadAngle == 270) {
                System.out.println("left");
            }
           
        }

        
    }
