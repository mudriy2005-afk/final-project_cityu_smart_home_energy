package energy.model;

/** Refrigerator: always on, but the compressor only runs part of the time (duty cycle). */
public class Refrigerator extends Appliance {
    private static final double DUTY_CYCLE = 0.35;

    public Refrigerator(String name, double powerWatts) {
        super(name, powerWatts, 0, 0);
    }

    @Override
    public String getType() { return ApplianceFactory.FRIDGE; }

    @Override
    public boolean isRunningAt(int hour) { return true; } // 24 hours a day

    @Override
    public double getEffectivePower(int hour) { return getPowerWatts() * DUTY_CYCLE; }

    @Override
    public String getEfficiencyTip() {
        return "Keep the fridge at 3-5 C, do not overfill it and keep the door seals clean.";
    }
}
