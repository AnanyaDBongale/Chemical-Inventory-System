package com.mycompany.chemproject;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnChangePassword;

    public LoginFrame() {
        setTitle("Chemical Inventory - Login");
        setSize(360, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        // Form Labels & Textfields
        add(new JLabel(" Username:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel(" Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        // Action Buttons
        btnLogin = new JButton("Login");
        btnChangePassword = new JButton("Change Password");

        add(btnLogin);
        add(btnChangePassword);

        // Login Listener
        btnLogin.addActionListener(e -> {
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (UserDAO.validateUser(user, pass)) {
                JOptionPane.showMessageDialog(this, "Login Successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
                openDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Change Password Listener
        btnChangePassword.addActionListener(e -> {
            String user = txtUsername.getText().trim();

            // Check if username field is empty
            if (user.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter your username first before changing password.", 
                    "Username Required", 
                    JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocus();
                return;
            }

            ChangePasswordFrame passFrame = new ChangePasswordFrame(user);
            passFrame.setVisible(true);
        });
    }

    private void openDashboard() {
        new DashboardFrame().setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
