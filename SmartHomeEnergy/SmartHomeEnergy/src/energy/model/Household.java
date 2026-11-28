package energy.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** A household: owns a list of appliances and an optional solar system. */
public class Household {
    private String name;
    private final List<Appliance> appliances = new ArrayList<>();
    private SolarPanel solar = new SolarPanel(0);

    public Household(String name) { this.name = name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public SolarPanel getSolar() { return solar; }
    public void setSolar(SolarPanel solar) { this.solar = Objects.requireNonNull(solar); }

    public List<Appliance> getAppliances() { return Collections.unmodifiableList(appliances); }

    public void addAppliance(Appliance a) { appliances.add(Objects.requireNonNull(a)); }

    public boolean removeAppliance(int index) {
        if (index < 0 || index >= appliances.size()) {
            return false;
        }
        appliances.remove(index);
        return true;
    }

    public void replaceAppliances(List<Appliance> list) {
        appliances.clear();
        appliances.addAll(list);
    }

    public void clearAppliances() { appliances.clear(); }
}
