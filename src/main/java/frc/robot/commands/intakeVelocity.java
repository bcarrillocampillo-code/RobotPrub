
package frc.robot.commands;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.Shooter;


public class intakeVelocity extends Command {

  Intake intake;
  Shooter shooter;
  private final Timer time;
  
  public intakeVelocity(Intake intake, Shooter shooter) {
    this.intake = intake;
    this.shooter = shooter;

    addRequirements(intake);
    addRequirements(shooter);

    time = new Timer();
  }

  
  @Override
  public void initialize() {
    time.restart();
  }

 
  @Override
  public void execute() {

    /* 

    if (intake.rpm() < 200) {
      intake.intakeVel(200);
    } else {
      time.start();
      intake.intakeVel(200);
      shooter.shooterMo(1);
    }

    */

  }

  
  @Override
  public void end(boolean interrupted) {
    /* 
    intake.intakeMove(0);
    shooter.shooterMo(0);
    */
  }

  
  @Override
  public boolean isFinished() {
    return time.hasElapsed(3);
  }
}
