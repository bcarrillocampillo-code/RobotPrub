// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Shooter;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class ShootMove extends Command {
  
  Shooter shooter;
  boolean shotRev;

  public ShootMove(Shooter shooter, boolean shotRev) {
    this.shooter = shooter;
    this.shotRev = shotRev;
    

    addRequirements(shooter);
  }

  
  @Override
  public void initialize() {}

  
  @Override
  public void execute() {

    if (shotRev == false) {
      shooter.shooterMo(-0.8);
    } else {
      shooter.shooterMo(0.8);
    }
  }

  
  @Override
  public void end(boolean interrupted) {
    shooter.shooterStop();
  }

  
  @Override
  public boolean isFinished() {
    return false;
  }
}
