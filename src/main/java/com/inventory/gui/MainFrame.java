package com.inventory.gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Inventory Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen

        // We can add a simple menu bar or title
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Enterprise Inventory Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        
        add(titlePanel, BorderLayout.NORTH);

        // Add the management panel
        ProductManagementPanel contentPanel = new ProductManagementPanel();
        add(contentPanel, BorderLayout.CENTER);
    }
}
