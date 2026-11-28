package energy.model;

/** Rooftop solar system: free and clean energy, depends on the sun and the weather. */
public class SolarPanel implements EnergySource {
    private static final double SYSTEM_EFFICIENCY = 0.85;
    private double capacityKw;

    public SolarPanel(double capacityKw) {
        setCapacityKw(capacityKw);
    }

    public double getCapacityKw() { return capacityKw; }

    public void setCapacityKw(double capacityKw) {
        if (capacityKw < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative.");
        }
        this.capacityKw = capacityKw;
    }

    @Override
    public String getName() { return "Solar Panel"; }

    @Override
    public double getGenerationKwh(int hour, double weatherFactor) {
        if (hour < 7 || hour >= 19) {
            return 0; // no sunlight
        }
        double sun = Math.sin(Math.PI * (hour - 7 + 0.5) / 12.0); // peaks at midday
        return capacityKw * sun * weatherFactor * SYSTEM_EFFICIENCY;
    }

    @Override
    public double getCostPerKwh(int hour) { return 0; }

    @Override
    public double getCo2PerKwh() { return 0; }
}
