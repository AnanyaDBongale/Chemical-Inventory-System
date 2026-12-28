package com.mycompany.chemproject;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordFrame extends JFrame {

    private JPasswordField txtOldPassword, txtNewPassword, txtConfirmPassword;
    private JButton btnUpdate, btnCancel;
    private String currentUsername;

    public ChangePasswordFrame(String username) {
        this.currentUsername = username;

        setTitle("Change Password");
        setSize(380, 240);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        // Form Fields
        add(new JLabel(" Old Password:"));
        txtOldPassword = new JPasswordField();
        add(txtOldPassword);

        add(new JLabel(" New Password:"));
        txtNewPassword = new JPasswordField();
        add(txtNewPassword);

        add(new JLabel(" Confirm Password:"));
        txtConfirmPassword = new JPasswordField();
        add(txtConfirmPassword);

        // Buttons
        btnUpdate = new JButton("Update Password");
        btnCancel = new JButton("Cancel");

        add(btnUpdate);
        add(btnCancel);

        // Action Listener for Update
        btnUpdate.addActionListener(e -> {
            String oldPass = new String(txtOldPassword.getPassword()).trim();
            String newPass = new String(txtNewPassword.getPassword()).trim();
            String confirmPass = new String(txtConfirmPassword.getPassword()).trim();

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = UserDAO.updatePassword(currentUsername, oldPass, newPass);

            if (success) {
                JOptionPane.showMessageDialog(this, "Password updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect old password. Please try again.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Action Listener for Cancel
        btnCancel.addActionListener(e -> this.dispose());
    }
}
