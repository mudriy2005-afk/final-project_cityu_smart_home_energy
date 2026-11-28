package energy.model;

/** Air conditioner: colder thermostat and hot afternoons increase power draw. */
public class AirConditioner extends Appliance {
    private double temperature; // thermostat setting in Celsius

    public AirConditioner(String name, double powerWatts, int startHour, int endHour, double temperature) {
        super(name, powerWatts, startHour, endHour);
        setTemperature(temperature);
    }

    public double getTemperature() { return temperature; }

    public void setTemperature(double temperature) {
        if (temperature < 16 || temperature > 30) {
            throw new IllegalArgumentException("Thermostat must be between 16 and 30 C.");
        }
        this.temperature = temperature;
    }

    @Override
    public String getType() { return ApplianceFactory.AIR_CON; }

    @Override
    public double getEffectivePower(int hour) {
        double factor = Math.max(0.7, 1 + (24 - temperature) * 0.06); // ~6% per degree below 24 C
        if (hour >= 12 && hour < 17) {
            factor *= 1.15; // hot afternoon: compressor works harder
        }
        return getPowerWatts() * factor;
    }

    @Override
    public String getEfficiencyTip() {
        if (temperature < 24) {
            return "Raise the thermostat to 24-25 C; each degree saves about 6% energy.";
        }
        return "Clean the filters monthly and use a fan together with the AC.";
    }

    @Override
    public double getExtraValue() { return temperature; }
}
