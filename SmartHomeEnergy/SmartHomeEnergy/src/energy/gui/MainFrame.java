package energy.gui;

import energy.model.Appliance;
import energy.model.ApplianceFactory;
import energy.model.Household;
import energy.model.SolarPanel;
import energy.simulation.EnergySimulator;
import energy.simulation.SimulationResult;
import energy.storage.DataStorage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Main window of the Smart Home Energy Simulator (SDG 7: Affordable and Clean Energy). */
public class MainFrame extends JFrame {
    private static final String[] WEATHER_NAMES = {"Sunny", "Cloudy", "Rainy"};
    private static final double[] WEATHER_FACTORS = {1.0, 0.5, 0.2};

    private final Household household = new Household("My Home");
    private final DataStorage storage = new DataStorage();
    private final EnergySimulator simulator = new EnergySimulator();

    // Appliance tab
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Type", "Name", "Power (W)", "Start", "End", "Extra", "Daily kWh"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> typeBox = new JComboBox<>(ApplianceFactory.TYPES);
    private final JTextField nameField = new JTextField(12);
    private final JSpinner powerSpin = new JSpinner(new SpinnerNumberModel(1500, 1, 10000, 10));
    private final JSpinner startSpin = new JSpinner(new SpinnerNumberModel(20, 0, 23, 1));
    private final JSpinner endSpin = new JSpinner(new SpinnerNumberModel(6, 0, 23, 1));
    private final JSpinner extraSpin = new JSpinner(new SpinnerNumberModel(24.0, 0.0, 1000.0, 1.0));
    private final JLabel extraLabel = new JLabel("Thermostat (C):");

    // Simulation tab
    private final JSpinner solarSpin = new JSpinner(new SpinnerNumberModel(3.0, 0.0, 20.0, 0.5));
    private final JComboBox<String> weatherBox = new JComboBox<>(WEATHER_NAMES);
    private final ChartPanel chart = new ChartPanel();
    private final JTextArea resultArea = new JTextArea();
    private final JButton saveHistoryBtn = new JButton("Save result to history");
    private SimulationResult lastResult;
    private String lastWeather = "";

    // History tab
    private final JTextArea historyArea = new JTextArea();

    public MainFrame() {
        super("Smart Home Energy Simulator - SDG 7");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Appliances", buildApplianceTab());
        tabs.addTab("2. Simulation", buildSimulationTab());
        tabs.addTab("3. History", buildHistoryTab());
        add(tabs);

        loadInitialData();
    }

    // ================= Appliance tab =================
    private JPanel buildApplianceTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setBorder(BorderFactory.createTitledBorder("Add appliance (hours 0-23; start = end means 24 hours)"));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Power (W):"));
        form.add(powerSpin);
        form.add(new JLabel("Start hour:"));
        form.add(startSpin);
        form.add(new JLabel("End hour:"));
        form.add(endSpin);
        form.add(extraLabel);
        form.add(extraSpin);
        JButton addBtn = new JButton("Add");
        form.add(addBtn);

        typeBox.addActionListener(e -> applyTypeDefaults());
        addBtn.addActionListener(e -> addAppliance());
        applyTypeDefaults();

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton deleteBtn = new JButton("Delete selected");
        JButton saveBtn = new JButton("Save to file");
        JButton loadBtn = new JButton("Load from file");
        JButton sampleBtn = new JButton("Load sample home");
        buttons.add(deleteBtn);
        buttons.add(saveBtn);
        buttons.add(loadBtn);
        buttons.add(sampleBtn);

        deleteBtn.addActionListener(e -> deleteSelected());
        saveBtn.addActionListener(e -> saveAppliances());
        loadBtn.addActionListener(e -> loadAppliances());
        sampleBtn.addActionListener(e -> loadSampleHome());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    /** Fill sensible default values when the appliance type changes. */
    private void applyTypeDefaults() {
        String type = (String) typeBox.getSelectedItem();
        boolean extraUsed = true;
        switch (type) {
            case ApplianceFactory.AIR_CON:
                setForm(1500, 22, 6, 24, "Thermostat (C):");
                break;
            case ApplianceFactory.FRIDGE:
                setForm(150, 0, 0, 0, "Extra (not used):");
                extraUsed = false;
                break;
            case ApplianceFactory.LIGHT:
                setForm(10, 18, 23, 6, "Number of bulbs:");
                break;
            case ApplianceFactory.TV:
                setForm(100, 19, 23, 0, "Extra (not used):");
                extraUsed = false;
                break;
            default:
                setForm(500, 9, 10, 0, "Extra (not used):");
                extraUsed = false;
                break;
        }
        extraSpin.setEnabled(extraUsed);
    }

    private void setForm(int power, int start, int end, double extra, String extraText) {
        powerSpin.setValue(power);
        startSpin.setValue(start);
        endSpin.setValue(end);
        extraSpin.setValue(extra);
        extraLabel.setText(extraText);
    }

    private void addAppliance() {
        try {
            Appliance a = ApplianceFactory.create(
                    (String) typeBox.getSelectedItem(),
                    nameField.getText(),
                    ((Number) powerSpin.getValue()).doubleValue(),
                    ((Number) startSpin.getValue()).intValue(),
                    ((Number) endSpin.getValue()).intValue(),
                    ((Number) extraSpin.getValue()).doubleValue());
            household.addAppliance(a);
            nameField.setText("");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a row first.");
            return;
        }
        household.removeAppliance(row);
        refreshTable();
    }

    private void saveAppliances() {
        try {
            storage.saveAppliances(household.getAppliances());
            JOptionPane.showMessageDialog(this, "Saved to data/appliances.csv");
        } catch (IOException ex) {
            showError("Could not save: " + ex.getMessage());
        }
    }

    private void loadAppliances() {
        try {
            if (!storage.appliancesFileExists()) {
                showError("No saved file yet. Save your appliances first.");
                return;
            }
            household.replaceAppliances(storage.loadAppliances());
            refreshTable();
        } catch (IOException ex) {
            showError("Could not load: " + ex.getMessage());
        }
    }

    private void loadSampleHome() {
        household.clearAppliances();
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.AIR_CON, "Bedroom AC", 1500, 22, 6, 22));
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.AIR_CON, "Living Room AC", 1800, 13, 17, 24));
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.FRIDGE, "Kitchen Fridge", 150, 0, 0, 0));
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.LIGHT, "Evening Lights", 40, 18, 23, 6));
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.TV, "Living Room TV", 120, 19, 23, 0));
        household.addAppliance(ApplianceFactory.create(ApplianceFactory.WASHER, "Washing Machine", 500, 19, 20, 0));
        refreshTable();
    }

    private void loadInitialData() {
        try {
            if (storage.appliancesFileExists()) {
                household.replaceAppliances(storage.loadAppliances());
                refreshTable();
                return;
            }
        } catch (IOException ignored) {
            // fall back to sample data
        }
        loadSampleHome();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Appliance a : household.getAppliances()) {
            double extra = a.getExtraValue();
            tableModel.addRow(new Object[]{
                    a.getType(), a.getName(), a.getPowerWatts(), a.getStartHour(), a.getEndHour(),
                    extra > 0 ? String.valueOf(extra) : "-",
                    String.format(Locale.US, "%.2f", a.getDailyKwh())});
        }
    }

    // ================= Simulation tab =================
    private JPanel buildSimulationTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.add(new JLabel("Solar capacity (kW):"));
        controls.add(solarSpin);
        controls.add(new JLabel("Weather:"));
        controls.add(weatherBox);
        JButton runBtn = new JButton("Run 24-hour simulation");
        controls.add(runBtn);
        controls.add(saveHistoryBtn);
        saveHistoryBtn.setEnabled(false);

        runBtn.addActionListener(e -> runSimulation());
        saveHistoryBtn.addActionListener(e -> saveHistory());

        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setText("Press \"Run 24-hour simulation\" to see the results.");

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chart, new JScrollPane(resultArea));
        split.setResizeWeight(0.5);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void runSimulation() {
        if (household.getAppliances().isEmpty()) {
            showError("Add at least one appliance first.");
            return;
        }
        household.setSolar(new SolarPanel(((Number) solarSpin.getValue()).doubleValue()));
        int w = weatherBox.getSelectedIndex();
        lastWeather = WEATHER_NAMES[w];
        lastResult = simulator.run(household, WEATHER_FACTORS[w]);

        chart.setResult(lastResult);
        resultArea.setText(buildReport(lastResult));
        resultArea.setCaretPosition(0);
        saveHistoryBtn.setEnabled(true);
    }

    private String buildReport(SimulationResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "Total energy demand : %.2f kWh%n", r.getTotalKwh()));
        sb.append(String.format(Locale.US, "From solar (clean)  : %.2f kWh (%.0f%%)%n", r.getSolarKwh(), r.getRenewableShare() * 100));
        sb.append(String.format(Locale.US, "From grid           : %.2f kWh%n", r.getGridKwh()));
        sb.append(String.format(Locale.US, "Electricity cost    : RM %.2f (without solar: RM %.2f)%n", r.getCostRm(), r.getCostWithoutSolarRm()));
        sb.append(String.format(Locale.US, "Money saved by solar: RM %.2f%n", r.getCostWithoutSolarRm() - r.getCostRm()));
        sb.append(String.format(Locale.US, "CO2 emissions       : %.2f kg%n", r.getCo2Kg()));
        sb.append("Energy rating       : ").append(r.getRating()).append(System.lineSeparator());

        sb.append(System.lineSeparator()).append("Usage by appliance (highest first):").append(System.lineSeparator());
        for (Map.Entry<String, Double> e : r.getSortedUsage()) {
            sb.append(String.format(Locale.US, "  - %-22s %.2f kWh%n", e.getKey(), e.getValue()));
        }

        sb.append(System.lineSeparator()).append("Recommendations:").append(System.lineSeparator());
        int i = 1;
        for (String rec : r.getRecommendations()) {
            sb.append(i++).append(". ").append(rec).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private void saveHistory() {
        if (lastResult == null) {
            return;
        }
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String line = String.format(Locale.US, "%s,%s,%.1f,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%s",
                time, household.getName(), household.getSolar().getCapacityKw(), lastWeather,
                lastResult.getTotalKwh(), lastResult.getSolarKwh(), lastResult.getGridKwh(),
                lastResult.getCostRm(), lastResult.getCo2Kg(), lastResult.getRating().substring(0, 1));
        try {
            storage.appendHistory(line);
            saveHistoryBtn.setEnabled(false);
            refreshHistory();
            JOptionPane.showMessageDialog(this, "Result saved to data/history.csv");
        } catch (IOException ex) {
            showError("Could not save history: " + ex.getMessage());
        }
    }

    // ================= History tab =================
    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshHistory());
        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
        refreshHistory();
        return panel;
    }

    private void refreshHistory() {
        try {
            List<String> lines = storage.readHistory();
            historyArea.setText(lines.isEmpty()
                    ? "No history yet. Run a simulation and save the result."
                    : String.join(System.lineSeparator(), lines));
        } catch (IOException ex) {
            historyArea.setText("Could not read history: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= Chart =================
    /** Simple bar chart: hourly demand split into solar (green) and grid (orange). */
    private static class ChartPanel extends JPanel {
        private SimulationResult result;

        void setResult(SimulationResult result) {
            this.result = result;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 55, right = 20, top = 35, bottom = 35;
            int plotW = getWidth() - left - right;
            int plotH = getHeight() - top - bottom;

            g2.setColor(getForeground());
            g2.drawString("Hourly electricity demand (kWh)", left, 20);

            if (result == null || plotW <= 0 || plotH <= 0) {
                g2.drawString("Run a simulation to see the chart.", left, top + 30);
                g2.dispose();
                return;
            }

            double[] demand = result.getHourlyDemand();
            double[] solar = result.getHourlySolarUsed();
            double[] grid = result.getHourlyGrid();

            double max = 0.1;
            for (double d : demand) {
                max = Math.max(max, d);
            }

            // axes and y labels
            g2.drawLine(left, top, left, top + plotH);
            g2.drawLine(left, top + plotH, left + plotW, top + plotH);
            for (int i = 0; i <= 4; i++) {
                int y = top + plotH - (int) (plotH * i / 4.0);
                g2.drawString(String.format(Locale.US, "%.1f", max * i / 4.0), 8, y + 4);
                g2.drawLine(left - 3, y, left, y);
            }

            double barW = plotW / 24.0;
            for (int h = 0; h < 24; h++) {
                int x = left + (int) (h * barW);
                int w = Math.max(1, (int) barW - 4);
                int solarH = (int) (solar[h] / max * plotH);
                int gridH = (int) (grid[h] / max * plotH);

                g2.setColor(new Color(46, 160, 67));
                g2.fillRect(x + 2, top + plotH - solarH, w, solarH);
                g2.setColor(new Color(240, 140, 30));
                g2.fillRect(x + 2, top + plotH - solarH - gridH, w, gridH);

                g2.setColor(getForeground());
                g2.drawString(String.valueOf(h), x + (int) barW / 2 - 4, top + plotH + 16);
            }

            // legend
            int lx = left + plotW - 190;
            g2.setColor(new Color(46, 160, 67));
            g2.fillRect(lx, 10, 12, 12);
            g2.setColor(getForeground());
            g2.drawString("Solar", lx + 16, 21);
            g2.setColor(new Color(240, 140, 30));
            g2.fillRect(lx + 70, 10, 12, 12);
            g2.setColor(getForeground());
            g2.drawString("Grid", lx + 86, 21);

            g2.drawString("Hour of day", left + plotW / 2 - 25, getHeight() - 5);
            g2.dispose();
        }
    }
}
