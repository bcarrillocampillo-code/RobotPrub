// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Shooter extends SubsystemBase {
 
  SparkMax shootMo = new SparkMax(15, MotorType.kBrushed);        // objetos o variables 
  SparkMaxConfig configSho = new SparkMaxConfig();

  /** Creates a new Intake. */
  public Shooter() {                     //constructor 



    configSho
    .inverted(false)          //invertido 
    .idleMode(IdleMode.kBrake)          //freno 
    .smartCurrentLimit(60);  // 1 - 60

    shootMo.configure(configSho, null, null);
     
  }

  @Override
  public void periodic() {
    
  }

  public void shooterMo (double speedMotor) {
    shootMo.set(speedMotor);
  }

  public void shooterStop () {
    shootMo.set(0);
  }
}
