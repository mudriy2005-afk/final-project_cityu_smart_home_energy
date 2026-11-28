package energy.simulation;

import energy.model.Appliance;
import energy.model.GridSupply;
import energy.model.Household;
import energy.model.SolarPanel;

import java.util.List;
import java.util.Locale;

/** Simulates one day (24 hours) of electricity use, hour by hour. */
public class EnergySimulator {

    public SimulationResult run(Household house, double weatherFactor) {
        SimulationResult result = new SimulationResult();
        SolarPanel solar = house.getSolar();
        GridSupply grid = new GridSupply();
        List<Appliance> appliances = house.getAppliances();

        double total = 0, solarTotal = 0, gridTotal = 0, wasted = 0, peakGrid = 0;
        double cost = 0, costNoSolar = 0, co2 = 0;

        for (int hour = 0; hour < 24; hour++) {
            double demand = 0;
            for (Appliance a : appliances) {
                double kwh = a.getHourlyKwh(hour); // runtime polymorphism
                demand += kwh;
                result.addApplianceUsage(a.getName(), kwh);
            }

            double generated = solar.getGenerationKwh(hour, weatherFactor);
            double fromSolar = Math.min(generated, demand);   // use solar first
            double fromGrid = demand - fromSolar;             // grid covers the rest
            wasted += generated - fromSolar;

            result.setHour(hour, demand, fromSolar, fromGrid);

            total += demand;
            solarTotal += fromSolar;
            gridTotal += fromGrid;
            if (GridSupply.isPeak(hour)) {
                peakGrid += fromGrid;
            }
            cost += fromGrid * grid.getCostPerKwh(hour);
            costNoSolar += demand * grid.getCostPerKwh(hour);
            co2 += fromGrid * grid.getCo2PerKwh();
        }

        result.setTotals(total, solarTotal, gridTotal, wasted, peakGrid, cost, costNoSolar, co2);
        buildRecommendations(result, house);
        return result;
    }

    /** Decision-making: choose advice depending on the numbers. */
    private void buildRecommendations(SimulationResult r, Household house) {
        double total = r.getTotalKwh();
        if (total <= 0) {
            r.addRecommendation("No appliances are running. Add appliances and schedule their usage hours.");
            return;
        }

        for (Appliance a : house.getAppliances()) {
            double share = a.getDailyKwh() / total;
            if (share >= 0.25) {
                r.addRecommendation(String.format(Locale.US, "%s uses %.0f%% of your energy. %s",
                        a.getName(), share * 100, a.getEfficiencyTip()));
            }
        }

        double capacity = house.getSolar().getCapacityKw();
        if (capacity == 0) {
            r.addRecommendation("Consider installing a 3 kW rooftop solar system to reduce grid use and CO2.");
        } else if (r.getWastedSolarKwh() > 1.0) {
            r.addRecommendation(String.format(Locale.US,
                    "%.1f kWh of solar energy was unused. Move heavy loads (washing machine, AC) to 10:00-16:00 or add a battery.",
                    r.getWastedSolarKwh()));
        }

        if (r.getGridKwh() > 0 && r.getPeakGridKwh() / r.getGridKwh() > 0.6) {
            r.addRecommendation("Over 60% of grid energy is used at peak tariff (08:00-22:00). Shift flexible loads to off-peak hours.");
        }

        if (total > 25) {
            r.addRecommendation("Daily consumption is high. Review the largest appliances first.");
        }

        if (r.getRecommendations().isEmpty()) {
            r.addRecommendation("Well done! Your energy use is efficient. Keep up the good habits.");
        }
    }
}
