package gui;

import lang.LanguageManager;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {
        setTitle(LanguageManager.getString("dashboard.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        BackgroundPanel backgroundPanel = new BackgroundPanel("Dashboard.jpg");
        backgroundPanel.setLayout(new GridBagLayout());
        setContentPane(backgroundPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.gridx = 0;
        gbc.gridy = 0;

        Font buttonFont = new Font("SansSerif", Font.BOLD, 24);

        // Patient Management Button
        JButton patientButton = new JButton(LanguageManager.getString("patient_management"));
        patientButton.setFont(buttonFont);
        patientButton.addActionListener(e -> new PatientManagement());
        backgroundPanel.add(patientButton, gbc);
        gbc.gridy++;

        // Doctor Management Button
        JButton doctorButton = new JButton(LanguageManager.getString("doctor_management"));
        doctorButton.setFont(buttonFont);
        doctorButton.addActionListener(e -> new DoctorManagement());
        backgroundPanel.add(doctorButton, gbc);
        gbc.gridy++;

        // Appointment Management Button
        JButton appointmentButton = new JButton(LanguageManager.getString("appointment_management"));
        appointmentButton.setFont(buttonFont);
        appointmentButton.addActionListener(e -> new AppointmentManagement());
        backgroundPanel.add(appointmentButton, gbc);
        gbc.gridy++;

        // Follow-Up Reminder Button
        JButton followUpButton = new JButton(LanguageManager.getString("dashboard.followup"));
        followUpButton.setFont(buttonFont);
        followUpButton.addActionListener(e -> new FollowUpReminder());
        backgroundPanel.add(followUpButton, gbc);
        gbc.gridy++;

        // Emergency Dashboard Button
        JButton emergencyButton = new JButton("Emergency Dashboard");
        emergencyButton.setFont(buttonFont);
        emergencyButton.addActionListener(e -> new EmergencyDashboard());
        backgroundPanel.add(emergencyButton, gbc);
        gbc.gridy++;

        // Patient Visit Summary Button
        JButton reportButton = new JButton("Patient Visit Summary");
        reportButton.setFont(buttonFont);
        reportButton.addActionListener(e -> new PatientVisitReport());
        backgroundPanel.add(reportButton, gbc);
        gbc.gridy++;

        // Logout Button
        JButton logoutButton = new JButton(LanguageManager.getString("logout"));
        logoutButton.setFont(buttonFont);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        backgroundPanel.add(logoutButton, gbc);

        setVisible(true);
    }

    // ✅ Main method for direct execution
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainDashboard());
    }
}
