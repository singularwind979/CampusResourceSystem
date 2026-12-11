package com.zhaoyuyang.crs.view.swing;

import com.zhaoyuyang.crs.view.swing.frame.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * GUI entry point for the Campus Resource System (CRS).
 * Launches the Swing login window on the Event Dispatch Thread.
 * Run this class to start the desktop UI independently, or let {@code SystemMain}
 * route here when {@code viewType=swing}.
 */
public final class SwingMain {

    private SwingMain() {
    }

    /**
     * Launches the Swing UI on the Event Dispatch Thread.
     * Called by {@code SystemMain} for routing, or directly by {@link #main}.
     */
    public static void launch() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // fall back to the default cross-platform look and feel
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /**
     * Standalone entry point for the Swing UI.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        launch();
    }
}