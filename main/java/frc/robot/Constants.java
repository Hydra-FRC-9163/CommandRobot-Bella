package frc.robot;

public final class Constants {
  public static class OperatorConstants {
    public static final double deadzone = 0.04;

    public static final int fred = 0;
    public static final int input = 1;
  }

  public static class MotorConstants {
    public static final int dt = 4;
    public static final int df = 3;
    public static final int et = 2;
    public static final int ef = 1;

    public static final int garra = 14;
    public static final int braco = 15;
  }

  public static class SensorConstants {
    public static final int channelA = 1;
    public static final int channelB = 2;
    public static final boolean reversed = false;

    public static final int DigitalInput = 0;
    public static final double debounceTime = 0.1;
    public static final double distanciaAlvo = 4.0;
    }

  public static class armConstants {
    public static final double kP = 0.05;
    public static final double kI = 0.003;
    public static final double kD = 0.003;
    public static final double tolerancia = 1;
    
    public static final double kS = 0.0;
    public static final double kG = 0.05;
    public static final double kV = 0.0;
    
    public static final double grausPorRotacao = 3.0;

    public static final double rotacaoIda = 30.0;
    public static final double rotacaoVolta = 0.0;

    public static final double limiteMax = 50.0;
    public static final double limiteMin = 0.0;

    public static final double pidDeadzone = 0.08;
  }
}
