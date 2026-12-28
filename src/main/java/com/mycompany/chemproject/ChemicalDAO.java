package com.mycompany.chemproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class ChemicalDAO {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final long EXPIRING_SOON_DAYS = 30L;

    // Insert a new chemical into the database
    public static boolean addChemical(Chemical c) {
        if (c == null) {
            return false;
        }

        String sql = "INSERT INTO chemicals (name, quantity, unit, purchase_date, mfg_date, expiry_date, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Chemproject.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, c.getName());
            pstmt.setDouble(2, c.getQuantity());
            pstmt.setString(3, c.getUnit());
            pstmt.setString(4, c.getPurchaseDate());
            pstmt.setString(5, c.getMfgDate());
            pstmt.setString(6, c.getExpiryDate());
            pstmt.setString(7, c.getDescription());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Insert Error: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all chemicals from database with dynamic status calculation
    public static List<Chemical> getAllChemicals() {
        List<Chemical> list = new ArrayList<>();
        String sql = "SELECT id, name, quantity, unit, purchase_date, mfg_date, expiry_date, description FROM chemicals";

        try (Connection conn = Chemproject.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String expiryDateStr = rs.getString("expiry_date");
                String status = evaluateStatus(expiryDateStr);

                Chemical c = new Chemical(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("quantity"),
                    rs.getString("unit"),
                    rs.getString("purchase_date"),
                    rs.getString("mfg_date"),
                    expiryDateStr,
                    status,
                    rs.getString("description")
                );
                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Fetch Error: " + e.getMessage());
        }
        return list;
    }

    // Delete a chemical by ID
    public static boolean deleteChemical(int id) {
        String sql = "DELETE FROM chemicals WHERE id = ?";

        try (Connection conn = Chemproject.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete Error: " + e.getMessage());
            return false;
        }
    }

    // Evaluates status dynamically using strict DD-MM-YYYY format
    public static String evaluateStatus(String expiryDateStr) {
        if (expiryDateStr == null || expiryDateStr.trim().isEmpty()) {
            return "UNKNOWN";
        }

        try {
            LocalDate expiryDate = LocalDate.parse(expiryDateStr.trim(), DATE_FORMATTER);
            LocalDate today = LocalDate.now();

            if (expiryDate.isBefore(today)) {
                return "EXPIRED";
            }

            long daysLeft = ChronoUnit.DAYS.between(today, expiryDate);
            if (daysLeft <= EXPIRING_SOON_DAYS) {
                return "EXPIRING SOON";
            }

            return "SAFE";
        } catch (DateTimeParseException e) {
            return "INVALID DATE";
        }
    }
}