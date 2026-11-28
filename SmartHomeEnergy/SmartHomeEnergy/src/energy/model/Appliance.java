package energy.model;

/**
 * Abstract base class for every household appliance (ABSTRACTION + ENCAPSULATION).
 * Subclasses define how much power they really draw and give their own saving tip.
 */
public abstract class Appliance {
    private String name;
    private double powerWatts;
    private int startHour; // inclusive, 0-23
    private int endHour;   // exclusive, 0-23 (start == end means 24 hours)

    protected Appliance(String name, double powerWatts, int startHour, int endHour) {
        setName(name);
        setPowerWatts(powerWatts);
        setStartHour(startHour);
        setEndHour(endHour);
    }

    // ---------- Getters and setters with validation (ENCAPSULATION) ----------
    public String getName() { return name; }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim().replace(',', ' '); // commas would break the CSV file
    }

    public double getPowerWatts() { return powerWatts; }

    public final void setPowerWatts(double powerWatts) {
        if (powerWatts <= 0) {
            throw new IllegalArgumentException("Power must be greater than 0 W.");
        }
        this.powerWatts = powerWatts;
    }

    public int getStartHour() { return startHour; }

    public final void setStartHour(int startHour) {
        checkHour(startHour);
        this.startHour = startHour;
    }

    public int getEndHour() { return endHour; }

    public final void setEndHour(int endHour) {
        checkHour(endHour);
        this.endHour = endHour;
    }

    private static void checkHour(int hour) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("Hour must be between 0 and 23.");
        }
    }

    // ---------- Abstract methods (each subclass overrides: POLYMORPHISM) ----------
    /** Display name of the appliance category. */
    public abstract String getType();

    /** Real power draw (W) at a given hour, after applying the appliance's behaviour. */
    public abstract double getEffectivePower(int hour);

    /** Energy-saving advice specific to this appliance. */
    public abstract String getEfficiencyTip();

    /** Extra parameter stored in the file (thermostat, number of bulbs, ...). 0 if unused. */
    public double getExtraValue() { return 0; }

    // ---------- Shared behaviour ----------
    /** Is the appliance scheduled to run at this hour? Supports overnight windows (e.g. 22 to 6). */
    public boolean isRunningAt(int hour) {
        if (startHour == endHour) {
            return true;
        }
        if (startHour < endHour) {
            return hour >= startHour && hour < endHour;
        }
        return hour >= startHour || hour < endHour; // wraps past midnight
    }

    /** Energy used in one hour, in kWh. */
    public double getHourlyKwh(int hour) {
        return isRunningAt(hour) ? getEffectivePower(hour) / 1000.0 : 0.0;
    }

    /** Energy used in a whole day, in kWh. */
    public double getDailyKwh() {
        double total = 0;
        for (int h = 0; h < 24; h++) {
            total += getHourlyKwh(h);
        }
        return total;
    }

    /** One line for the CSV data file. */
    public String toCsv() {
        return String.join(",", getType(), name, String.valueOf(powerWatts),
                String.valueOf(startHour), String.valueOf(endHour), String.valueOf(getExtraValue()));
    }

    @Override
    public String toString() {
        return getType() + " - " + name;
    }
}
