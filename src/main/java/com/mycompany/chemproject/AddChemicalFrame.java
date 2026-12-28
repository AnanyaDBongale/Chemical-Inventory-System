package com.mycompany.chemproject;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class AddChemicalFrame extends JFrame {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private JTextField txtName, txtQty, txtUnit, txtPurchaseDate, txtMfgDate, txtExpiryDate, txtDesc;
    private JButton btnSave, btnCancel;
    private DashboardFrame dashboardFrame;

    public AddChemicalFrame(DashboardFrame dashboardFrame) {
        this.dashboardFrame = dashboardFrame;

        setTitle("Add New Chemical");
        setSize(440, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Labels and Fields
        formPanel.add(new JLabel("Chemical Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Quantity:"));
        txtQty = new JTextField();
        formPanel.add(txtQty);

        formPanel.add(new JLabel("Unit (e.g., ml, g):"));
        txtUnit = new JTextField();
        formPanel.add(txtUnit);

        formPanel.add(new JLabel("Purchase Date (DD-MM-YYYY):"));
        txtPurchaseDate = new JTextField();
        formPanel.add(txtPurchaseDate);

        formPanel.add(new JLabel("Manufacture Date (DD-MM-YYYY):"));
        txtMfgDate = new JTextField();
        formPanel.add(txtMfgDate);

        formPanel.add(new JLabel("Expiry Date (DD-MM-YYYY):"));
        txtExpiryDate = new JTextField();
        formPanel.add(txtExpiryDate);

        formPanel.add(new JLabel("Description (Optional):"));
        txtDesc = new JTextField();
        formPanel.add(txtDesc);

        // Buttons
        btnSave = new JButton("Save Chemical");
        btnCancel = new JButton("Cancel");

        formPanel.add(btnSave);
        formPanel.add(btnCancel);

        add(formPanel);

        // Save Action Listener
        btnSave.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                String qtyStr = txtQty.getText().trim();
                String unit = txtUnit.getText().trim();
                String purchaseDate = txtPurchaseDate.getText().trim();
                String mfgDate = txtMfgDate.getText().trim();
                String expiryDate = txtExpiryDate.getText().trim();
                String desc = txtDesc.getText().trim();

                if (name.isEmpty() || qtyStr.isEmpty() || unit.isEmpty()
                        || purchaseDate.isEmpty() || mfgDate.isEmpty() || expiryDate.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double qty = Double.parseDouble(qtyStr);
                if (!Double.isFinite(qty) || qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                LocalDate parsedPurchase = parseStrictDate(purchaseDate);
                LocalDate parsedMfg = parseStrictDate(mfgDate);
                LocalDate parsedExpiry = parseStrictDate(expiryDate);

                if (parsedPurchase == null || parsedMfg == null || parsedExpiry == null) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Please enter all dates in valid DD-MM-YYYY format (for example, 24-12-2026).",
                        "Date Format Error",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (parsedExpiry.isBefore(parsedMfg)) {
                    int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Expiry date is earlier than manufacture date. Save anyway?",
                        "Check Dates",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                Chemical c = new Chemical(name, qty, unit, purchaseDate, mfgDate, expiryDate, desc);
                boolean success = ChemicalDAO.addChemical(c);

                if (success) {
                    JOptionPane.showMessageDialog(this, "Chemical saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                    if (dashboardFrame != null) {
                        dashboardFrame.loadChemicalData();
                    }

                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save data to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Cancel Action Listener
        btnCancel.addActionListener(e -> this.dispose());
    }

    private LocalDate parseStrictDate(String value) {
        try {
            return LocalDate.parse(value, DATE_FORMATTER);
        } catch (Exception ex) {
            return null;
        }
    }
}