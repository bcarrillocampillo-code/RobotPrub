// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkMax;

import java.io.ObjectInputFilter.Config;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Intake extends SubsystemBase {

  SparkMax intakeMotor = new SparkMax(14, MotorType.kBrushed);
  SparkMaxConfig configIntake = new SparkMaxConfig();
  SparkClosedLoopController intakePID = intakeMotor.getClosedLoopController();

  private RelativeEncoder encoder;
  private double kp, ki, kd;

  double desiredspeedrpm = 100;

  
  public Intake() {

    configIntake
    .inverted(false)
    .idleMode(IdleMode.kBrake)
    .smartCurrentLimit(65);

    intakeMotor.configure(configIntake, null, null);


    /* 
    configIntake
    .inverted(true)
    .idleMode(IdleMode.kBrake)
    .smartCurrentLimit(65)
    .closedLoop.pid(kp, ki, kd)
    .maxMotion.maxVelocity(0)
    .maxAcceleration(0)
    .allowedClosedLoopError(0);
    intakeMotor.configure(configIntake, null, null);
    
    
    encoder = intakeMotor.getEncoder();
    */
    
  }

  @Override
  public void periodic() {
    
    /* 

    SmartDashboard.putNumber("NEO RPM", rpm());

    SmartDashboard.putNumber("PID_kP", kp);
    SmartDashboard.putNumber("PID_kI", ki);
    SmartDashboard.putNumber("PID_kD", kp);

    double newP = SmartDashboard.getNumber("PID_kP", kp);
    double newI = SmartDashboard.getNumber("PID_kI", ki);
    double newD = SmartDashboard.getNumber("PID_kD", kp);

    if (newP != kp || newI != ki || newD != kd) {
    kp = newP;
    ki = newI;
    kd = newD;

    configIntake.closedLoop.pid(kp, ki, kd);
    intakeMotor.configure(configIntake, null, null);
    }

    */
    
  }
  

  public void intakeMove (double speedMotor) {
    intakeMotor.set(speedMotor);
  }

  public void intakeStop () {
    intakeMotor.set(0);
  }

  /* 

  public void intakeVel (double speedMotor) {
    intakePID.setReference(speedMotor, ControlType.kVelocity);
  }

  public double rpm () {
    return encoder.getVelocity();
  }

  */

  
}
