package energy.model;

/** National electricity grid with peak / off-peak tariff (illustrative values, can be changed). */
public class GridSupply implements EnergySource {
    private static final double PEAK_RATE = 0.50;     // RM per kWh, 08:00-21:59
    private static final double OFF_PEAK_RATE = 0.30; // RM per kWh
    private static final double CO2_KG_PER_KWH = 0.585;

    public static boolean isPeak(int hour) { return hour >= 8 && hour < 22; }

    @Override
    public String getName() { return "National Grid"; }

    @Override
    public double getGenerationKwh(int hour, double weatherFactor) { return Double.MAX_VALUE; }

    @Override
    public double getCostPerKwh(int hour) { return isPeak(hour) ? PEAK_RATE : OFF_PEAK_RATE; }

    @Override
    public double getCo2PerKwh() { return CO2_KG_PER_KWH; }
}
