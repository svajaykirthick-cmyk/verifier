package com.inventory.gui;

import com.inventory.Product;
import com.inventory.ProductDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ProductManagementPanel extends JPanel {
    private ProductDAO productDAO;
    private JTable productTable;
    private DefaultTableModel tableModel;

    private JTextField nameField, skuField, categoryField, quantityField, priceField;
    private int selectedProductId = -1;

    public ProductManagementPanel() {
        productDAO = new ProductDAO();
        setLayout(new BorderLayout());

        // Top Panel for Inputs
        JPanel inputPanel = new JPanel(new GridLayout(2, 6, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("SKU:"));
        skuField = new JTextField();
        inputPanel.add(skuField);

        inputPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        inputPanel.add(categoryField);

        inputPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        inputPanel.add(quantityField);

        inputPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        inputPanel.add(priceField);

        add(inputPanel, BorderLayout.NORTH);

        // Center Panel for Table
        String[] columns = {"ID", "Name", "SKU", "Category", "Quantity", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productTable.getSelectedRow() != -1) {
                int row = productTable.getSelectedRow();
                selectedProductId = (int) tableModel.getValueAt(row, 0);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                skuField.setText((String) tableModel.getValueAt(row, 2));
                categoryField.setText((String) tableModel.getValueAt(row, 3));
                quantityField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                priceField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
            }
        });

        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Bottom Panel for Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addProduct());
        buttonPanel.add(addButton);

        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> updateProduct());
        buttonPanel.add(updateButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteProduct());
        buttonPanel.add(deleteButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearFields());
        buttonPanel.add(clearButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load data initially
        refreshTable();
    }

    private void addProduct() {
        try {
            Product p = new Product(
                    nameField.getText(),
                    skuField.getText(),
                    categoryField.getText(),
                    Integer.parseInt(quantityField.getText()),
                    Double.parseDouble(priceField.getText())
            );
            if (productDAO.addProduct(p)) {
                JOptionPane.showMessageDialog(this, "Product added successfully!");
                refreshTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add product (Check for duplicate SKU!).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity or price format.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        if (selectedProductId != -1) {
            try {
                Product p = new Product(
                        selectedProductId,
                        nameField.getText(),
                        skuField.getText(),
                        categoryField.getText(),
                        Integer.parseInt(quantityField.getText()),
                        Double.parseDouble(priceField.getText())
                );
                if (productDAO.updateProduct(p)) {
                    JOptionPane.showMessageDialog(this, "Product updated successfully!");
                    refreshTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update product.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity or price format.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a product from the table to update.");
        }
    }

    private void deleteProduct() {
        if (selectedProductId != -1) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (productDAO.deleteProduct(selectedProductId)) {
                    JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                    refreshTable();
                    clearFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete product.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a product from the table to delete.");
        }
    }

    private void clearFields() {
        selectedProductId = -1;
        nameField.setText("");
        skuField.setText("");
        categoryField.setText("");
        quantityField.setText("");
        priceField.setText("");
        productTable.clearSelection();
    }

    private void refreshTable() {
        tableModel.setRowCount(0); // clear existing data
        List<Product> products = productDAO.getAllProducts();
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getSku(),
                    p.getCategory(),
                    p.getQuantity(),
                    p.getPrice()
            });
        }
    }
}
