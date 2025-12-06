package com.millionaire;

import com.millionaire.database.DatabaseManager;
import com.millionaire.ui.MainMenuFrame;

import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Main application entry point
 * Demonstrates: Application lifecycle management, proper initialization
 */
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        try {
            // Set look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not set system look and feel", e);
        }

        // Initialize database
        try {
            DatabaseManager.getInstance();
            LOGGER.info("Database initialized successfully");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database", e);
            JOptionPane.showMessageDialog(
                null,
                "Failed to initialize database. Please check the logs.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }

        // Add shutdown hook to close database properly
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("Shutting down application...");
            DatabaseManager.getInstance().shutdown();
        }));

        // Start GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainMenuFrame mainMenu = new MainMenuFrame();
            mainMenu.setVisible(true);
        });
    }
}
