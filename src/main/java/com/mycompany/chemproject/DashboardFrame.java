package com.mycompany.chemproject;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DashboardFrame extends JFrame {

    private JTable chemicalTable;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JLabel lblAlertBanner;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<Chemical> currentChemicals = new ArrayList<>();

    public DashboardFrame() {
        setTitle("Chemical Inventory Dashboard");
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Container (Header + Search + Persistent Alert Banner)
        JPanel northContainer = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Chemical Inventory System", JLabel.LEFT);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search: "));
        txtSearch = new JTextField(15);
        searchPanel.add(txtSearch);

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        lblAlertBanner = new JLabel("Status: All chemicals are SAFE", JLabel.LEFT);
        lblAlertBanner.setFont(new Font("Arial", Font.BOLD, 13));
        lblAlertBanner.setOpaque(true);
        lblAlertBanner.setBackground(new Color(212, 237, 218));
        lblAlertBanner.setForeground(new Color(21, 87, 36));
        lblAlertBanner.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(lblAlertBanner, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Setup (Column 0 stores the real DB ID; displayed as serial no. via renderer/logic)
        String[] columns = {
            "ID", "Name", "Quantity", "Unit", "Purchased",
            "Mfg Date", "Expiry Date", "Status", "Description"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        chemicalTable = new JTable(tableModel);
        chemicalTable.setRowHeight(25);

        sorter = new TableRowSorter<>(tableModel);
        chemicalTable.setRowSorter(sorter);

        // Apply Custom Pastel Color Renderer for Status
        StatusTableCellRenderer renderer = new StatusTableCellRenderer();
        for (int i = 0; i < chemicalTable.getColumnCount(); i++) {
            chemicalTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scrollPane = new JScrollPane(chemicalTable);
        add(scrollPane, BorderLayout.CENTER);

        // Search Key Listener (escaped so symbols like +, (, [ won't crash regexFilter)
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                }
            }
        });

        // Bottom Action Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnAdd = new JButton("+ Add Chemical");
        JButton btnDelete = new JButton("Delete Selected Chemical");

        btnAdd.setBackground(new Color(0, 123, 255));
        btnAdd.setForeground(Color.WHITE);
        btnDelete.setBackground(new Color(220, 53, 69));
        btnDelete.setForeground(Color.WHITE);

        btnAdd.addActionListener(e -> {
            AddChemicalFrame addFrame = new AddChemicalFrame(this);
            addFrame.setVisible(true);
            addFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                    loadChemicalData();
                    checkExpiryAlerts(currentChemicals);
                }
            });
        });

        btnDelete.addActionListener(e -> deleteChemicalRecord());

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnDelete);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initial Data Load and Check
        loadChemicalData();
        checkExpiryAlerts(currentChemicals);
    }

    public void loadChemicalData() {
        tableModel.setRowCount(0);
        currentChemicals = ChemicalDAO.getAllChemicals();

        int serialNo = 1;
        int expiredCount = 0;
        int expiringSoonCount = 0;

        for (Chemical c : currentChemicals) {
            String status = c.getStatus();
            if ("EXPIRED".equalsIgnoreCase(status)) {
                expiredCount++;
            } else if ("EXPIRING SOON".equalsIgnoreCase(status)) {
                expiringSoonCount++;
            }

            tableModel.addRow(new Object[]{
                serialNo++,
                c.getName(),
                c.getQuantity(),
                c.getUnit(),
                c.getPurchaseDate(),
                c.getMfgDate(),
                c.getExpiryDate(),
                status,
                c.getDescription()
            });
        }

        updateAlertBanner(expiredCount, expiringSoonCount);
    }

    private void updateAlertBanner(int expiredCount, int expiringSoonCount) {
        if (expiredCount > 0) {
            lblAlertBanner.setText("ALERT: " + expiredCount + " EXPIRED, " + expiringSoonCount + " EXPIRING SOON");
            lblAlertBanner.setBackground(new Color(248, 215, 218));
            lblAlertBanner.setForeground(new Color(114, 28, 36));
        } else if (expiringSoonCount > 0) {
            lblAlertBanner.setText("WARNING: " + expiringSoonCount + " chemical(s) EXPIRING SOON (within 30 days)");
            lblAlertBanner.setBackground(new Color(255, 243, 205));
            lblAlertBanner.setForeground(new Color(133, 100, 4));
        } else {
            lblAlertBanner.setText("Status: All chemicals are SAFE");
            lblAlertBanner.setBackground(new Color(212, 237, 218));
            lblAlertBanner.setForeground(new Color(21, 87, 36));
        }
    }

    private void deleteChemicalRecord() {
        int selectedRow = chemicalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a chemical to delete.",
                "Selection Required",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = chemicalTable.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= currentChemicals.size()) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to match selected row. Refreshing list.",
                "Sync Warning",
                JOptionPane.WARNING_MESSAGE
            );
            loadChemicalData();
            return;
        }

        Chemical target = currentChemicals.get(modelRow);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete: " + target.getName() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (ChemicalDAO.deleteChemical(target.getId())) {
                JOptionPane.showMessageDialog(
                    this,
                    "Chemical deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
                loadChemicalData();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Failed to delete record.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void checkExpiryAlerts(List<Chemical> list) {
        StringBuilder expiredDetails = new StringBuilder();
        StringBuilder soonDetails = new StringBuilder();
        int expiredCount = 0;
        int expiringSoonCount = 0;

        for (Chemical c : list) {
            String status = c.getStatus();
            if ("EXPIRED".equalsIgnoreCase(status)) {
                expiredCount++;
                expiredDetails.append("  • ").append(c.getName())
                              .append(" (Expiry: ").append(c.getExpiryDate()).append(")\n");
            } else if ("EXPIRING SOON".equalsIgnoreCase(status)) {
                expiringSoonCount++;
                soonDetails.append("  • ").append(c.getName())
                          .append(" (Expiry: ").append(c.getExpiryDate()).append(")\n");
            }
        }

        if (expiredCount > 0 || expiringSoonCount > 0) {
            StringBuilder msg = new StringBuilder("Inventory Alert:\n\n");
            if (expiredCount > 0) {
                msg.append("EXPIRED (").append(expiredCount).append("):\n").append(expiredDetails).append("\n");
            }
            if (expiringSoonCount > 0) {
                msg.append("EXPIRING SOON (").append(expiringSoonCount).append("):\n").append(soonDetails);
            }

            JTextArea textArea = new JTextArea(msg.toString().trim());
            textArea.setEditable(false);
            textArea.setOpaque(false);
            textArea.setFont(new Font("Arial", Font.PLAIN, 13));

            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(textArea),
                "Expiry Alert Warning",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Custom Cell Renderer for Pastel Table Colors
    private static class StatusTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            Object statusObj = table.getModel().getValueAt(modelRow, 7);
            String status = statusObj != null ? statusObj.toString() : "";

            if (!isSelected) {
                if ("EXPIRED".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(248, 215, 218)); // Soft Red
                    c.setForeground(new Color(114, 28, 36));
                } else if ("EXPIRING SOON".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(255, 243, 205)); // Soft Yellow
                    c.setForeground(new Color(133, 100, 4));
                } else if ("SAFE".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(212, 237, 218)); // Soft Green
                    c.setForeground(new Color(21, 87, 36));
                } else if ("INVALID DATE".equalsIgnoreCase(status) || "UNKNOWN".equalsIgnoreCase(status)) {
                    c.setBackground(new Color(226, 227, 229)); // Soft Gray
                    c.setForeground(new Color(56, 61, 65));
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
            }
            return c;
        }
    }
}