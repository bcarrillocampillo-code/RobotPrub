// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Intake extends SubsystemBase {

  SparkMax intakeMotor = new SparkMax(14, MotorType.kBrushed);
  SparkMaxConfig configIntake = new SparkMaxConfig();

  /** Creates a new Intake. */
  public Intake() {
    configIntake
    .inverted(true)
    .idleMode(IdleMode.kBrake)
    .smartCurrentLimit(65);

    intakeMotor.configure(configIntake, null, null);
  }

  @Override
  public void periodic() {
    
  }

  public void intakeMove (double speedMotor) {
    intakeMotor.set(speedMotor);
  }

  public void intakeStop () {
    intakeMotor.set(0);
  }
}
