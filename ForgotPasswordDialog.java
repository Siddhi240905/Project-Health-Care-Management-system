package gui;

import db.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ForgotPasswordDialog extends JDialog {

    public ForgotPasswordDialog(JFrame parent) {
        super(parent, "Reset Password", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(6, 1, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();

        JLabel roleLabel = new JLabel("Role:");
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Admin", "Doctor", "Lab Technician"});

        JLabel newPassLabel = new JLabel("New Password:");
        JPasswordField newPassField = new JPasswordField();

        JButton resetBtn = new JButton("Reset Password");

        resetBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String newPassword = new String(newPassField.getPassword()).trim();
            String role = (String) roleBox.getSelectedItem();

            if (username.isEmpty() || newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            String table = switch (role) {
                case "Doctor" -> "doctors";
                case "Lab Technician" -> "lab_technicians";
                default -> "users";
            };

            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE " + table + " SET password=? WHERE username=?");
                stmt.setString(1, newPassword);
                stmt.setString(2, username);

                int updated = stmt.executeUpdate();
                if (updated > 0) {
                    JOptionPane.showMessageDialog(this, "Password reset successful.");
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "User not found.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        add(userLabel);
        add(userField);
        add(roleLabel);
        add(roleBox);
        add(newPassLabel);
        add(newPassField);
        add(resetBtn);

        setVisible(true);
    }
}
