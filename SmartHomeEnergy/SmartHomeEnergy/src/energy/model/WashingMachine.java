package energy.model;

/** Washing machine: the motor and heater do not run at the rated power all the time. */
public class WashingMachine extends Appliance {
    private static final double LOAD_FACTOR = 0.6;

    public WashingMachine(String name, double powerWatts, int startHour, int endHour) {
        super(name, powerWatts, startHour, endHour);
    }

    @Override
    public String getType() { return ApplianceFactory.WASHER; }

    @Override
    public double getEffectivePower(int hour) { return getPowerWatts() * LOAD_FACTOR; }

    @Override
    public String getEfficiencyTip() {
        return "Wash with cold water, run full loads and schedule it between 10:00 and 16:00 to use solar power.";
    }
}
