package energy.model;

/** Television: uses full power while watching and a small standby power otherwise. */
public class Television extends Appliance {
    private static final double STANDBY_KWH = 0.003; // 3 W

    public Television(String name, double powerWatts, int startHour, int endHour) {
        super(name, powerWatts, startHour, endHour);
    }

    @Override
    public String getType() { return ApplianceFactory.TV; }

    @Override
    public double getEffectivePower(int hour) { return getPowerWatts(); }

    /** Overrides the base method to add standby consumption outside the watching hours. */
    @Override
    public double getHourlyKwh(int hour) {
        return isRunningAt(hour) ? super.getHourlyKwh(hour) : STANDBY_KWH;
    }

    @Override
    public String getEfficiencyTip() {
        return "Turn the TV off at the wall to avoid standby power and lower screen brightness.";
    }
}
