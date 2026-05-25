package com.inventory;

import com.inventory.gui.MainFrame;
import javax.swing.SwingUtilities;

public class MainApplication {

    public static void main(String[] args) {
        // Initialize the DB schema and dummy data
        System.out.println("Initializing Database...");
        DatabaseHelper.initializeDatabase();
        System.out.println("Database Initialized.");

        // Start the Swing UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            com.inventory.gui.LoginFrame loginFrame = new com.inventory.gui.LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
