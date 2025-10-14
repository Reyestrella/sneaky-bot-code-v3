package frc.robot;


import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.util.sendable.SendableRegistry;


import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkBase.PersistMode;
import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;


public class Robot extends TimedRobot {
  
  private final SparkMax m_leftLeader = new SparkMax(3, MotorType.kBrushless);
  private final SparkMax m_leftFollower = new SparkMax(2, MotorType.kBrushless);
  private final SparkMax m_rightLeader = new SparkMax(5, MotorType.kBrushless);
  private final SparkMax m_rightFollower = new SparkMax(4, MotorType.kBrushless);
  private final SparkMax m_coralDrive = new SparkMax(7, MotorType.kBrushed);
  private final SparkMax m_algaeDrive = new SparkMax(6, MotorType.kBrushed);
  private final SparkMax m_deepClimb = new SparkMax(1, MotorType.kBrushless);
  private final DifferentialDrive m_robotDrive = new DifferentialDrive(m_leftLeader::set, m_rightLeader::set);
  private final XboxController m_controller = new XboxController(0);


  
  private double m_speed = 0.3; 
  private double m_turnSpeed = 0.5; 
  private boolean drivinghasFinished = false;   


  Timer m_timer = new Timer(); 
  Timer algae_timer = new Timer();
  boolean algae_drive_down = false;
  String state = "ALGAE UP";
  boolean algae_drive_up = true;
  SparkMaxConfig config = new SparkMaxConfig(); 
 
  /** Called once at the beginning of the robot program. */
  public Robot() {
    
    SendableRegistry.addChild(m_robotDrive, m_leftLeader);
    SendableRegistry.addChild(m_robotDrive, m_rightLeader);


    
    config.voltageCompensation(12.0);
    config.smartCurrentLimit(40);
   
    config.follow(m_leftLeader);
    m_leftFollower.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);


    config.follow(m_rightLeader);
    m_rightFollower.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);


    config.disableFollowerMode();
    m_rightLeader.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);


    config.inverted(true);
    m_leftLeader.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }


  /** This function is run once each time the robot enters autonomous mode. */
  @Override
  public void autonomousInit() {
    m_timer.restart();
  }


  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {
    /*
    *Autonomous code here, moves the robot forward a bit at slow speed
    *algae arm comes down cuz why not
    */
   
    
    if (m_timer.get() < 2)
    {
      m_robotDrive.arcadeDrive(-0.2, 0.0, false);
    }
    else
    {
      m_robotDrive.arcadeDrive(0.0, 0.0, false);
      drivinghasFinished = true;
    }


    
    if (drivinghasFinished)
    {
      m_robotDrive.arcadeDrive(0.0, 0.0, false);
     
      m_timer.restart();
     
      if (m_timer.get() < 1)
      {
        m_coralDrive.set(-0.6);
      }
      else
      {
        m_coralDrive.set(0.0);
      }
    }
  }


  /** This function is called once each time the robot enters teleoperated mode. */
  @Override
  public void teleopInit() {}
 
  @Override
  public void teleopPeriodic() {
    
    double forward = m_controller.getLeftTriggerAxis();
    double backward = m_controller.getRightTriggerAxis();
    double move = forward - backward;


    
    move *= m_speed;


    
    double turn = m_controller.getRightX();
    turn *= m_turnSpeed;


    
    m_robotDrive.arcadeDrive(move, turn);


    
    if (m_controller.getXButtonPressed())
    {
      m_speed += 0.1;
      if (m_speed > 0.6) {
        m_speed = 0.6;
      }
    }
    else if (m_controller.getAButtonPressed())
    {
      m_speed -= 0.1;
      if (m_speed < 0.3) {
        m_speed = 0.3;       }
    }


    
    if(m_controller.getBButtonPressed())
    {
      m_algaeDrive.set(0.2);
    }
    else if (m_controller.getBButtonReleased())
    {
      m_algaeDrive.stopMotor();
    }


    if (m_controller.getYButtonPressed())
    {
      m_algaeDrive.set(-0.2);
    }
    else if (m_controller.getYButtonReleased())
    {
      m_algaeDrive.stopMotor();
    }
    if (!m_controller.getYButton() && !m_controller.getBButton() && !m_controller.getLeftBumperButton() && !m_controller.getRightBumperButton()) {
    switch (state) {
      case "ALGAE UP":
        algae_timer.reset();
        m_algaeDrive.stopMotor();
        m_coralDrive.stopMotor();
        if (m_controller.getLeftY() > 0.5) {
          algae_timer.start();
          state = "ALGAE G DOWN";
        }
        break;
      case "ALGAE DOWN":
        algae_timer.reset();
        m_algaeDrive.stopMotor();
        m_coralDrive.set(-0.6);
        if (m_controller.getLeftY() < -0.5) {
          algae_timer.start();
          state = "ALGAE G UP";
        }
        break;
      case "ALGAE G UP":
        m_coralDrive.stopMotor();
        m_algaeDrive.set(-0.2);
        if (algae_timer.get() > 1) {
          state = "ALGAE UP";
        }
        break;
      case "ALGAE G DOWN":
        m_algaeDrive.set(0.2);
        if (algae_timer.get() > 0.75) {
          state = "ALGAE DOWN";
        }
        break;
      case "MANUEL":
      
      break;
}
    }
    
    //SmartDashboard.putBoolean("algea drive", algae_drive_down);
    SmartDashboard.putString("state", state);
    
    
    
    if (m_controller.getLeftStickButtonPressed())
    {
      m_deepClimb.set(0.3);
    }
    else if (m_controller.getLeftStickButtonReleased())
    {
      m_deepClimb.stopMotor(); 
    }


    if (m_controller.getRightStickButtonPressed())
    {
      m_deepClimb.set(-0.3);
    }
    else if (m_controller.getRightStickButtonReleased())
    {
      m_deepClimb.stopMotor();
    }




    
    if (m_controller.getLeftBumperButtonPressed())
    {
      m_coralDrive.set(0.6);
    }
    else if (m_controller.getLeftBumperButtonReleased())
    {
      m_coralDrive.stopMotor();
    }


    if (m_controller.getRightBumperButtonPressed())
    {
      m_coralDrive.set(-0.6);
    }
    else if (m_controller.getRightBumperButtonReleased())
    {
      m_coralDrive.stopMotor();
    }
  }




  /** This function is called once each time the robot enters test mode. */
  @Override
  public void testInit() {}




  /** This function is called periodically during test mode. */
  @Override
  public void testPeriodic() {
   
  }
}

