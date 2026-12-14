package frc.robot.commands;

import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Calculo;
import frc.robot.Constants.armConstants;
import frc.robot.subsystems.ArmSubsystem;

public class Braco extends Command {
  // Variáveis
  public static double trigelaE, trigelaD;
  public static boolean botaoAnalDir, botaoAnalEsq;
  private static final double deadzone = armConstants.pidDeadzone;

  // Objetos
  private final Joystick fred;
  private final ArmSubsystem braco;

  public Braco(ArmSubsystem subsystem, Joystick fred) {
    this.fred = fred;
    this.braco = subsystem;

    addRequirements(subsystem);
  }

  public void Objetos() {
    // triggers
      trigelaD = fred.getRawAxis(3);
      trigelaE = fred.getRawAxis(2);
        trigelaD *= -1;

    // botões
      botaoAnalEsq = fred.getRawButton(9);
      botaoAnalDir = fred.getRawButton(10);
  }

  public void triggers() {
    if (Braco.trigelaE > deadzone) {
      Calculo.velBraco = trigelaE * 0.6;
    } else if (Braco.trigelaD < -deadzone) {
      Calculo.velBraco = trigelaD * 0.3;
    } else {
      Calculo.velBraco = 0;
    }
  }

  @Override
  public void initialize() {}

  @Override
  public void execute() {
    Objetos();
    triggers();
    braco.setVelArm(Calculo.velBraco);

    // Botoes PID
    if(botaoAnalEsq){
      braco.setPosicao(armConstants.rotacaoIda);
    } else if(botaoAnalDir){
      braco.setPosicao(armConstants.rotacaoVolta);
    }
  }

  @Override
  public void end(boolean interrupted) {
    braco.setVelArm(0);
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}
