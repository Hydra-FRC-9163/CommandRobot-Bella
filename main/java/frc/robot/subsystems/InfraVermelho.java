package frc.robot.subsystems;

import edu.wpi.first.math.filter.Debouncer;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.SensorConstants;

public class InfraVermelho extends SubsystemBase {
  private final DigitalInput input = new DigitalInput(SensorConstants.DigitalInput);
  private final Debouncer debouncer = new Debouncer(SensorConstants.debounceTime, Debouncer.DebounceType.kBoth);
  public static boolean parede;
  
  public InfraVermelho() {
  }

   public boolean temParede() {
    return parede;
  }

  @Override
  public void periodic() {
    boolean get = input.get();
    parede = debouncer.calculate(!get);
    
    SmartDashboard.putBoolean("Sensor Infravrmelho", get);
    SmartDashboard.putBoolean("Tem parede", parede);
  }
}