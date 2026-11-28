package energy;

import energy.gui.MainFrame;

import javax.swing.SwingUtilities;

/** Entry point of the Smart Home Energy Simulator (SDG 7). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
