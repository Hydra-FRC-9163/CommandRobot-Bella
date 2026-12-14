package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.SparkLowLevel.MotorType;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.ArmFeedforward;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.MotorConstants;
import frc.robot.Constants.armConstants;

public class ArmSubsystem extends SubsystemBase {
  // Objetos
  private final SparkMax armMotor = new SparkMax(MotorConstants.braco,
     MotorType.kBrushless);
  private final RelativeEncoder armEncoder = armMotor.getEncoder();

  // PID
  private final PIDController pid = new PIDController(
    armConstants.kP, armConstants.kI, armConstants.kD);

  // Variáveis
  private double rotacaoAlvo = 0.0;
  private boolean manual = false;

  public ArmSubsystem() {
    SparkMaxConfig configBraco = new SparkMaxConfig();
      configBraco.idleMode(IdleMode.kBrake);
      configBraco.smartCurrentLimit(20);
      armMotor.configure(configBraco, ResetMode.kResetSafeParameters,
         PersistMode.kPersistParameters);

    armEncoder.setPosition(0);
    pid.setTolerance(armConstants.tolerancia);
    pid.setIntegratorRange(-1, 1);
  }

  public double ffVolts(){
    ArmFeedforward ff = new ArmFeedforward(armConstants.kS, armConstants.kG, armConstants.kV);
    
    double graus = getPosicaoAtual() * armConstants.grausPorRotacao;
    return ff.calculate(Math.toRadians(graus), 0.0);
  }

  public double getPosicaoAtual(){
    return armEncoder.getPosition();
  }

  public void setVelArm(double velB){
    if(Math.abs(velB) > 0.001){
      manual = true;
      armMotor.setVoltage(velB * 12.0 + ffVolts());
    }
    
    double posicao = getPosicaoAtual();
    if((velB > 0 && posicao >= armConstants.limiteMax)
        || (velB < 0 && posicao <= armConstants.limiteMin)){
      manual = false;
      rotacaoAlvo = MathUtil.clamp(getPosicaoAtual(), armConstants.limiteMin,
       armConstants.limiteMax);
      pid.reset();
    }
  }

  public void setPosicao(double rotacao){
    if(!manual){
      rotacaoAlvo = MathUtil.clamp(rotacao, armConstants.limiteMin, armConstants.limiteMax);
    }
  }

  @Override
  public void periodic() {
    double posicao = getPosicaoAtual();

    if(!manual){
    double pidEmVolts = pid.calculate(posicao, rotacaoAlvo) * 12.0;
    double volts = pidEmVolts + ffVolts();
    armMotor.setVoltage(MathUtil.clamp(volts, -0.4, 0.8));
    }

    SmartDashboard.putNumber("Posicao do braco", posicao);
    SmartDashboard.putBoolean("Braço no alvo", pid.atSetpoint());
    SmartDashboard.putNumber("Rotações", rotacaoAlvo);
  }
}
