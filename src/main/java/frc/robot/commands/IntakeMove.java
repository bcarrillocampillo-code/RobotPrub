package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Intake;

public class IntakeMove extends Command {

  Intake intake;                     //nombres de objetos, variables o clases 
  boolean rev;

  public IntakeMove(Intake intake, boolean rev) {                  //constructor 
    this.intake = intake;
    this.rev = rev;

    addRequirements(intake);
  }

  @Override
  public void initialize() {          // otro constructor 

  }

  @Override
  public void execute() {          // 20 veces por segundo 

    if (rev){
      intake.intakeMove(1);
    } else {
      intake.intakeMove(-1);
    }
    
  }

  @Override
  public void end(boolean interrupted) {
    intake.intakeStop();
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
