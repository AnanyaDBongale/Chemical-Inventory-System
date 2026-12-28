package com.mycompany.chemproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Validates login credentials
    public static boolean validateUser(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        String sql = "SELECT 1 FROM users WHERE username = ? AND password = ? LIMIT 1";

        try (Connection conn = Chemproject.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Login Validation Error: " + e.getMessage());
            return false;
        }
    }

    // Verifies the old password and updates to the new password
    public static boolean updatePassword(String username, String oldPassword, String newPassword) {
        if (username == null || oldPassword == null || newPassword == null || newPassword.isBlank()) {
            return false;
        }

        String checkSql = "SELECT 1 FROM users WHERE username = ? AND password = ? LIMIT 1";
        String updateSql = "UPDATE users SET password = ? WHERE username = ? AND password = ?";

        try (Connection conn = Chemproject.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, username);
            checkStmt.setString(2, oldPassword);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    return false; // Old password verification failed
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newPassword);
                updateStmt.setString(2, username);
                updateStmt.setString(3, oldPassword);
                return updateStmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Password Update Error: " + e.getMessage());
            return false;
        }
    }
}