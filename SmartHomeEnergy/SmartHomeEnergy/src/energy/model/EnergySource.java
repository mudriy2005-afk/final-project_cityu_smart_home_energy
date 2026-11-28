package energy.model;

/** Interface (ABSTRACTION) for anything that supplies electricity to the household. */
public interface EnergySource {
    String getName();

    /** Energy available in the given hour (kWh). */
    double getGenerationKwh(int hour, double weatherFactor);

    /** Price in RM per kWh at the given hour. */
    double getCostPerKwh(int hour);

    /** Carbon emission in kg CO2 per kWh. */
    double getCo2PerKwh();
}
