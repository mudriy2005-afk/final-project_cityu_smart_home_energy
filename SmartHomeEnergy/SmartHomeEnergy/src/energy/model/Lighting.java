package energy.model;

/** Lighting: power is per bulb, multiplied by the number of bulbs. */
public class Lighting extends Appliance {
    private int bulbs;

    public Lighting(String name, double wattsPerBulb, int startHour, int endHour, int bulbs) {
        super(name, wattsPerBulb, startHour, endHour);
        setBulbs(bulbs);
    }

    public int getBulbs() { return bulbs; }

    public void setBulbs(int bulbs) {
        if (bulbs < 1) {
            throw new IllegalArgumentException("At least 1 bulb is required.");
        }
        this.bulbs = bulbs;
    }

    @Override
    public String getType() { return ApplianceFactory.LIGHT; }

    @Override
    public double getEffectivePower(int hour) { return getPowerWatts() * bulbs; }

    @Override
    public String getEfficiencyTip() {
        if (getPowerWatts() > 12) {
            return "Replace these bulbs with 9 W LED bulbs; they use up to 80% less energy.";
        }
        return "Switch lights off in empty rooms and use natural light in the daytime.";
    }

    @Override
    public double getExtraValue() { return bulbs; }
}
