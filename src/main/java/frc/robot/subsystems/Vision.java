package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Microseconds;
import static edu.wpi.first.units.Units.Milliseconds;
import static edu.wpi.first.units.Units.Seconds;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.apriltag.AprilTagFields;
import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableEntry;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.NetworkTablesJNI;
import edu.wpi.first.wpilibj.Alert;
import edu.wpi.first.wpilibj.Alert.AlertType;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import frc.robot.Constants.VisionConstants;
import frc.robot.LimelightHelpers;
import frc.robot.LimelightHelpers.PoseEstimate;
import frc.robot.Robot;

import java.awt.Desktop;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.photonvision.EstimatedRobotPose;
import org.photonvision.PhotonCamera;
import org.photonvision.PhotonPoseEstimator;
import org.photonvision.PhotonPoseEstimator.PoseStrategy;
import org.photonvision.PhotonUtils;
import org.photonvision.simulation.PhotonCameraSim;
import org.photonvision.simulation.SimCameraProperties;
import org.photonvision.simulation.VisionSystemSim;
import org.photonvision.targeting.PhotonPipelineResult;
import org.photonvision.targeting.PhotonTrackedTarget;
import swervelib.SwerveDrive;
import swervelib.telemetry.SwerveDriveTelemetry;


/**
 * Example PhotonVision class to aid in the pursuit of accurate odometry. Taken from
 * https://gitlab.com/ironclad_code/ironclad-2024/-/blob/master/src/main/java/frc/robot/vision/Vision.java?ref_type=heads
 */
public class Vision extends SubsystemBase
{

  private final SwerveDrive         swerveDrive;

  public Pose2d finalPose;

  private final SwerveSubsystem swerveSubsystem;

  public boolean useVision = true;
    private final Map<Integer, Double> lastTagDetectionTimes = new HashMap<>();

    // Subsystem & Limelight
    
    private final String limelightNames = "limelight-derof";

    // Pose estimation
    private double averageTagDistance = 0.0;
    private static PoseEstimate mt2;
    private static PoseEstimate oldMt = new PoseEstimate();

    //Logging
    List<Pose3d> allTagPoses = new ArrayList<>();

  public Vision (SwerveSubsystem swerveSubsystem) {

    mt2 = LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(limelightNames) == null ? new PoseEstimate():LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(limelightNames) ;

    this.swerveSubsystem = swerveSubsystem;

    
    swerveDrive = swerveSubsystem.getSwerveDrive();

  }

  public void periodic () {

    LimelightHelpers.SetRobotOrientation(
            limelightNames, 
            swerveDrive.getYaw().getDegrees(), 
            0, 0, 0, 0, 0
    );

    averageTagDistance = (mt2 == null) ? 0 : mt2.avgTagDist;

    // Calculate standard deviations
        double xyStdDev = VisionConstants.xyStdDevCoefficient 
                        * Math.pow(averageTagDistance, 2) 
        / ((LimelightHelpers.getTargetCount(limelightNames) == 0) ? 100 : LimelightHelpers.getTargetCount(limelightNames));

        lastTagDetectionTimes.put((int)LimelightHelpers.getFiducialID(limelightNames), Timer.getTimestamp());

        // Apply measurement standard deviations
        swerveDrive.setVisionMeasurementStdDevs(VecBuilder.fill(xyStdDev, xyStdDev, 9999999));

        // Process odometry and log vision data
        swerveSubsystem.filterOutOfFieldData();
        odometryWithVision(limelightNames, xyStdDev,0);

        
  }

  public void odometryWithVision(String limelightName, double xySTD, double thetaSTD) {
    if (LimelightHelpers.getTV(limelightNames) && LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(limelightNames) != null) {
        
        if (mt2 != null) {
            oldMt = mt2;
        }

        // Fetch latest bot pose
        mt2 = LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(limelightNames) == null ? new PoseEstimate():LimelightHelpers.getBotPoseEstimate_wpiBlue_MegaTag2(limelightNames) ;
        boolean doRejectUpdate = false;

        // Reject updates if robot is spinning too fast
        if (Math.abs(swerveSubsystem.velAng()) > 720) {
            doRejectUpdate = true;
        }

        // Reject updates if pose is out of field bounds
        boolean outOfBounds = 
               (mt2.pose.getX() < -Constants.fieldBorderMargin)
            || (mt2.pose.getX() > Constants.fieldLength + Constants.fieldBorderMargin)
            || (mt2.pose.getY() < -Constants.fieldBorderMargin)
            || (mt2.pose.getY() > Constants.fieldWidth + Constants.fieldBorderMargin);
            
        if (outOfBounds || mt2.tagCount == 0) {
            doRejectUpdate = true;
        }

        // Reject updates if there's a sudden position jump
        boolean suddenJump = 
               (Math.abs(oldMt.pose.getX() - mt2.pose.getX()) > 0.2)
            || (Math.abs(oldMt.pose.getY() - mt2.pose.getY()) > 0.2);

        if (suddenJump) {
            doRejectUpdate = true;
        }

        // Apply the update if valid
        if (!doRejectUpdate) {
            swerveDrive.addVisionMeasurement(mt2.pose, mt2.timestampSeconds);
        }
        
    }
  }
}

