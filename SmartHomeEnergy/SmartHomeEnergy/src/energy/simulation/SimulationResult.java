package energy.simulation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds everything produced by one 24-hour simulation run. */
public class SimulationResult {
    private final double[] hourlyDemand = new double[24];
    private final double[] hourlySolarUsed = new double[24];
    private final double[] hourlyGrid = new double[24];
    private final Map<String, Double> kwhByAppliance = new LinkedHashMap<>();
    private final List<String> recommendations = new ArrayList<>();

    private double totalKwh, solarKwh, gridKwh, wastedSolarKwh, peakGridKwh;
    private double costRm, costWithoutSolarRm, co2Kg;

    // Mutators are package-private: only the simulator may fill a result.
    void setHour(int h, double demand, double solarUsed, double grid) {
        hourlyDemand[h] = demand;
        hourlySolarUsed[h] = solarUsed;
        hourlyGrid[h] = grid;
    }

    void addApplianceUsage(String name, double kwh) { kwhByAppliance.merge(name, kwh, Double::sum); }
    void addRecommendation(String text) { recommendations.add(text); }

    void setTotals(double total, double solar, double grid, double wasted, double peakGrid,
                   double cost, double costNoSolar, double co2) {
        this.totalKwh = total; this.solarKwh = solar; this.gridKwh = grid;
        this.wastedSolarKwh = wasted; this.peakGridKwh = peakGrid;
        this.costRm = cost; this.costWithoutSolarRm = costNoSolar; this.co2Kg = co2;
    }

    public double[] getHourlyDemand() { return hourlyDemand.clone(); }
    public double[] getHourlySolarUsed() { return hourlySolarUsed.clone(); }
    public double[] getHourlyGrid() { return hourlyGrid.clone(); }
    public List<String> getRecommendations() { return recommendations; }

    public double getTotalKwh() { return totalKwh; }
    public double getSolarKwh() { return solarKwh; }
    public double getGridKwh() { return gridKwh; }
    public double getWastedSolarKwh() { return wastedSolarKwh; }
    public double getPeakGridKwh() { return peakGridKwh; }
    public double getCostRm() { return costRm; }
    public double getCostWithoutSolarRm() { return costWithoutSolarRm; }
    public double getCo2Kg() { return co2Kg; }

    public double getRenewableShare() { return totalKwh == 0 ? 0 : solarKwh / totalKwh; }

    /** Appliances sorted from highest to lowest energy use. */
    public List<Map.Entry<String, Double>> getSortedUsage() {
        List<Map.Entry<String, Double>> list = new ArrayList<>(kwhByAppliance.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return list;
    }

    /** Energy rating based on daily consumption. */
    public String getRating() {
        if (totalKwh <= 8) return "A (Excellent)";
        if (totalKwh <= 15) return "B (Good)";
        if (totalKwh <= 25) return "C (Average)";
        return "D (High consumption)";
    }
}
