
package frc.robot.commands.auto;

import com.pathplanner.lib.commands.PathPlannerAuto;

import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;

// NOTE:  Consider using this command inline, rather than writing a subclass.  For more
// information, see:
// https://docs.wpilib.org/en/stable/docs/software/commandbased/convenience-features.html
public class pruba extends SequentialCommandGroup {
  PathPlannerAuto emma = new PathPlannerAuto("prueba 2");
  public pruba() {
    addCommands(
      emma
    );
  }
}
