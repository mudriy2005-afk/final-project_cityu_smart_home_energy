# Smart Home Energy Simulator (SDG 7: Affordable and Clean Energy)

A Java Swing application that simulates a household's 24-hour electricity use, rooftop solar
generation, peak/off-peak cost and CO2 emissions, then gives energy-saving recommendations.

## Run
Requires JDK 11+ (no external libraries).

    mkdir out
    javac -d out $(find src -name "*.java")      # Windows: dir /s /b src\*.java > files.txt, then javac -d out @files.txt
    java -cp out energy.Main

Data files are created in the `data/` folder (`appliances.csv`, `history.csv`).

## Packages and classes
- `energy.model`: Appliance (abstract), AirConditioner, Refrigerator, Lighting, Television,
  WashingMachine, ApplianceFactory, EnergySource (interface), SolarPanel, GridSupply, Household
- `energy.simulation`: EnergySimulator, SimulationResult
- `energy.storage`: DataStorage (file I/O)
- `energy.gui`: MainFrame (Swing GUI + bar chart)
- `energy.Main`

## UML class diagram (Mermaid, paste into https://mermaid.live to export an image)

```mermaid
classDiagram
    class Appliance {
        <<abstract>>
        -String name
        -double powerWatts
        -int startHour
        -int endHour
        +getType() String*
        +getEffectivePower(int) double*
        +getEfficiencyTip() String*
        +isRunningAt(int) boolean
        +getHourlyKwh(int) double
        +getDailyKwh() double
        +toCsv() String
    }
    class AirConditioner { -double temperature }
    class Refrigerator
    class Lighting { -int bulbs }
    class Television
    class WashingMachine
    class ApplianceFactory { +create(...) Appliance$ }
    class EnergySource {
        <<interface>>
        +getName() String
        +getGenerationKwh(int, double) double
        +getCostPerKwh(int) double
        +getCo2PerKwh() double
    }
    class SolarPanel { -double capacityKw }
    class GridSupply
    class Household {
        -String name
        -List~Appliance~ appliances
        -SolarPanel solar
    }
    class EnergySimulator { +run(Household, double) SimulationResult }
    class SimulationResult
    class DataStorage
    class MainFrame
    Appliance <|-- AirConditioner
    Appliance <|-- Refrigerator
    Appliance <|-- Lighting
    Appliance <|-- Television
    Appliance <|-- WashingMachine
    EnergySource <|.. SolarPanel
    EnergySource <|.. GridSupply
    Household "1" o-- "*" Appliance
    Household o-- SolarPanel
    ApplianceFactory ..> Appliance : creates
    EnergySimulator ..> Household : reads
    EnergySimulator ..> SimulationResult : produces
    DataStorage ..> ApplianceFactory : uses
    MainFrame --> Household
    MainFrame --> EnergySimulator
    MainFrame --> DataStorage
```

## OOP checklist
- Encapsulation: private fields, getters/setters with validation (Appliance, SolarPanel, ...)
- Inheritance: Appliance -> 5 subclasses; EnergySource -> SolarPanel, GridSupply
- Polymorphism: overriding getEffectivePower, getEfficiencyTip, getHourlyKwh (Television), isRunningAt (Refrigerator); `List<Appliance>` calls subclass methods at runtime
- Abstraction: abstract class Appliance, interface EnergySource
- Collections: ArrayList, LinkedHashMap, List sorting with comparator
- File I/O: CSV save/load of appliances, CSV history log (java.nio.file)
