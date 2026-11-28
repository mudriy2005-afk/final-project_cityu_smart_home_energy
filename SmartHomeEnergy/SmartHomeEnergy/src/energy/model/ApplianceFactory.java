package energy.model;

/** Factory that builds the correct Appliance subclass from a type name (used by GUI and file loading). */
public final class ApplianceFactory {
    public static final String AIR_CON = "Air Conditioner";
    public static final String FRIDGE = "Refrigerator";
    public static final String LIGHT = "Lighting";
    public static final String TV = "Television";
    public static final String WASHER = "Washing Machine";

    public static final String[] TYPES = {AIR_CON, FRIDGE, LIGHT, TV, WASHER};

    private ApplianceFactory() { }

    /** @param extra thermostat for AC, number of bulbs for lighting, ignored for others */
    public static Appliance create(String type, String name, double power, int start, int end, double extra) {
        switch (type) {
            case AIR_CON: return new AirConditioner(name, power, start, end, extra);
            case FRIDGE:  return new Refrigerator(name, power);
            case LIGHT:   return new Lighting(name, power, start, end, (int) extra);
            case TV:      return new Television(name, power, start, end);
            case WASHER:  return new WashingMachine(name, power, start, end);
            default: throw new IllegalArgumentException("Unknown appliance type: " + type);
        }
    }
}
