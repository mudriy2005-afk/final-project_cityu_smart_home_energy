package energy.storage;

import energy.model.Appliance;
import energy.model.ApplianceFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** File I/O: saves/loads appliances and keeps a history of simulation runs (CSV files). */
public class DataStorage {
    public static final String HISTORY_HEADER =
            "Date,Home,Solar(kW),Weather,Total(kWh),Solar(kWh),Grid(kWh),Cost(RM),CO2(kg),Rating";

    private static final Path DIR = Paths.get("data");
    private static final Path APPLIANCE_FILE = DIR.resolve("appliances.csv");
    private static final Path HISTORY_FILE = DIR.resolve("history.csv");

    public boolean appliancesFileExists() { return Files.exists(APPLIANCE_FILE); }

    public void saveAppliances(List<Appliance> list) throws IOException {
        Files.createDirectories(DIR);
        try (BufferedWriter writer = Files.newBufferedWriter(APPLIANCE_FILE)) {
            for (Appliance a : list) {
                writer.write(a.toCsv());
                writer.newLine();
            }
        }
    }

    public List<Appliance> loadAppliances() throws IOException {
        List<Appliance> list = new ArrayList<>();
        if (!Files.exists(APPLIANCE_FILE)) {
            return list;
        }
        try (BufferedReader reader = Files.newBufferedReader(APPLIANCE_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    String[] p = line.split(",");
                    list.add(ApplianceFactory.create(p[0], p[1], Double.parseDouble(p[2]),
                            Integer.parseInt(p[3]), Integer.parseInt(p[4]), Double.parseDouble(p[5])));
                } catch (RuntimeException ex) {
                    System.err.println("Skipped invalid line: " + line);
                }
            }
        }
        return list;
    }

    public void appendHistory(String csvLine) throws IOException {
        Files.createDirectories(DIR);
        boolean isNew = !Files.exists(HISTORY_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(HISTORY_FILE,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (isNew) {
                writer.write(HISTORY_HEADER);
                writer.newLine();
            }
            writer.write(csvLine);
            writer.newLine();
        }
    }

    public List<String> readHistory() throws IOException {
        if (!Files.exists(HISTORY_FILE)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(HISTORY_FILE);
    }
}
