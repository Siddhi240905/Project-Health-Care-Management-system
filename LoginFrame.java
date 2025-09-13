package gui;

import db.DatabaseConnection;
import utils.OTPUtils;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JRadioButton adminRadio, doctorRadio, labRadio;

    public LoginFrame() {
        setTitle("Health Care Management System - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel background = new BackgroundPanel("Login.jpg");
        background.setLayout(new GridBagLayout());

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setOpaque(false);
        loginPanel.setPreferredSize(new Dimension(600, 450));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("SansSerif", Font.BOLD, 22);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 20);

        JLabel titleLabel = new JLabel("Health Care Management Login ", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Helvetica", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        loginPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        userLabel.setForeground(Color.WHITE);
        loginPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setFont(fieldFont);
        loginPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(labelFont);
        passLabel.setForeground(Color.WHITE);
        loginPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(fieldFont);
        loginPanel.add(passwordField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        adminRadio = new JRadioButton("Admin");
        doctorRadio = new JRadioButton("Doctor");
        labRadio = new JRadioButton("Lab Technician");

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminRadio);
        roleGroup.add(doctorRadio);
        roleGroup.add(labRadio);
        adminRadio.setSelected(true);

        for (JRadioButton rb : new JRadioButton[]{adminRadio, doctorRadio, labRadio}) {
            rb.setOpaque(false);
            rb.setForeground(Color.WHITE);
            rb.setFont(new Font("SansSerif", Font.BOLD, 18));
        }

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        rolePanel.setOpaque(false);
        rolePanel.add(adminRadio);
        rolePanel.add(doctorRadio);
        rolePanel.add(labRadio);
        loginPanel.add(rolePanel, gbc);

        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setFont(new Font("SansSerif", Font.PLAIN, 18));
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(forgotBtn);
        loginPanel.add(buttonPanel, gbc);

        loginButton.addActionListener(e -> login());
        forgotBtn.addActionListener(e -> forgotPassword());

        background.add(loginPanel);
        setContentPane(background);
        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (adminRadio.isSelected()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    dispose();
                    new MainDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }

            } else if (doctorRadio.isSelected()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM doctors WHERE username=? AND password=?");
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int doctorId = rs.getInt("id");
                    dispose();
                    new DoctorDashboard(doctorId);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }

            } else if (labRadio.isSelected()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM lab_technicians WHERE username=? AND password=?");
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int labId = rs.getInt("id");
                    dispose();
                    new LabDashboard(labId);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage());
        }
    }

    private void forgotPassword() {
        String username = JOptionPane.showInputDialog(this, "Enter your username:");
        if (username == null || username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty.");
            return;
        }

        String phone = JOptionPane.showInputDialog(this, "Enter your registered contact number:");
        if (phone == null || phone.isBlank()) {
            JOptionPane.showMessageDialog(this, "Contact number is required.");
            return;
        }

        String[] roles = {"Admin", "Doctor", "Lab Technician"};
        String selectedRole = (String) JOptionPane.showInputDialog(
                this, "Select your role:", "Role Verification",
                JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);

        if (selectedRole == null) return;

        String table = switch (selectedRole) {
            case "Admin" -> "users";
            case "Doctor" -> "doctors";
            case "Lab Technician" -> "lab_technicians";
            default -> null;
        };

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM " + table + " WHERE username=? AND contact_number=?");
            stmt.setString(1, username.trim());
            stmt.setString(2, phone.trim());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "No matching user found.");
                return;
            }

            // Send OTP securely
            String otp = OTPUtils.generateAndSendOTP(phone);
            if (otp != null) {
                String enteredOtp = JOptionPane.showInputDialog(this, "Enter the 6-digit OTP sent");
                if (enteredOtp == null || !OTPUtils.verifyOTP(phone, enteredOtp.trim())) {
                    JOptionPane.showMessageDialog(this, "OTP invalid or expired.");
                    return;
                }

                String newPassword = JOptionPane.showInputDialog(this, "Enter your new password:");
                if (newPassword == null || newPassword.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password cannot be empty.");
                    return;
                }

                PreparedStatement updateStmt = conn.prepareStatement("UPDATE " + table + " SET password=? WHERE username=?");
                updateStmt.setString(1, newPassword.trim());
                updateStmt.setString(2, username.trim());
                updateStmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Password reset successful.");
            } else {
                JOptionPane.showMessageDialog(this, "Unable to send OTP. Try again later.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
