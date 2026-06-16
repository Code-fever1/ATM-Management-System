package atm;

import atm.gui.MainFrame;

import javax.swing.*;

/**
 * Application entry point.
 * Sets system look-and-feel and launches the main window.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Look and feel unavailable: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = MainFrame.getInstance();
            frame.setVisible(true);
        });
    }
}
