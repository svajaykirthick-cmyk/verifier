package com.inventory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:inventory.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create products table
            String createTableSQL = "CREATE TABLE IF NOT EXISTS products ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "sku TEXT UNIQUE NOT NULL,"
                    + "category TEXT,"
                    + "quantity INTEGER DEFAULT 0,"
                    + "price REAL DEFAULT 0.0"
                    + ");";
            stmt.execute(createTableSQL);

            // Check if table is empty, if so, insert mock data
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM products");
            if (rs.next() && rs.getInt("total") == 0) {
                insertMockData(stmt);
            }

            String createUsersTableSQL = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT UNIQUE NOT NULL,"
                    + "password TEXT NOT NULL,"
                    + "role TEXT"
                    + ");";
            stmt.execute(createUsersTableSQL);

            // Check if users table is empty, if so, insert default admin
            ResultSet rsUsers = stmt.executeQuery("SELECT COUNT(*) AS total FROM users");
            if (rsUsers.next() && rsUsers.getInt("total") == 0) {
                stmt.executeUpdate("INSERT INTO users (username, password, role) VALUES ('admin', 'admin', 'administrator');");
                System.out.println("Default admin user created.");
            }

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    private static void insertMockData(Statement stmt) throws SQLException {
        String[] queries = {
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Laptop Pro 15', 'LP-15-2023', 'Electronics', 50, 1299.99);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Wireless Mouse', 'WM-001', 'Accessories', 200, 25.50);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Mech Keyboard', 'MK-87', 'Accessories', 150, 89.99);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Office Chair 2000', 'OC-2K', 'Furniture', 30, 199.00);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Standing Desk', 'SD-120', 'Furniture', 25, 349.50);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('USB-C Hub', 'UCH-05', 'Electronics', 300, 45.00);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('27-inch Monitor', 'MN-27-4K', 'Electronics', 40, 299.99);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Noise Cancelling Headphones', 'NCH-22', 'Audio', 80, 150.00);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Bluetooth Speaker', 'BS-50', 'Audio', 120, 59.99);",
                "INSERT INTO products (name, sku, category, quantity, price) VALUES ('Webcam HD', 'WC-1080', 'Accessories', 90, 75.00);"
        };

        for (String q : queries) {
            stmt.executeUpdate(q);
        }
        System.out.println("Mock data inserted successfully.");
    }
}
