package com.mycompany.chemproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class Chemproject {

    // Database Connection Parameters
    private static final String URL = "jdbc:mysql://localhost:3306/chemistry_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // Update with your MySQL password if set

    // Static Database Connection Method
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver Not Found: " + e.getMessage());
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Application Entry Point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}