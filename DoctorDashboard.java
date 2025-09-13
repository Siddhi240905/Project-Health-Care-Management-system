package gui;

import javax.swing.*;
import java.awt.*;

public class DoctorDashboard extends JFrame {

    private int doctorId;

    public DoctorDashboard(int doctorId) {
        this.doctorId = doctorId;

        setTitle("Doctor Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Dashboard.jpg");
        panel.setLayout(new GridBagLayout());
        setContentPane(panel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);
        gbc.gridy = 0;

        Font buttonFont = new Font("SansSerif", Font.BOLD, 24);

        // Appointments
        JButton appointmentButton = new JButton("View Appointments");
        appointmentButton.setFont(buttonFont);
        appointmentButton.addActionListener(e -> new DoctorAppointments(doctorId));
        panel.add(appointmentButton, gbc);
        gbc.gridy++;

        // Patient Records
        JButton patientRecordsButton = new JButton("Patient Records");
        patientRecordsButton.setFont(buttonFont);
        patientRecordsButton.addActionListener(e -> new DoctorPatientRecords(doctorId));
        panel.add(patientRecordsButton, gbc);
        gbc.gridy++;

        // Prescriptions
        JButton prescriptionButton = new JButton("Manage Prescriptions");
        prescriptionButton.setFont(buttonFont);
        prescriptionButton.addActionListener(e -> new PrescriptionManager(doctorId));
        panel.add(prescriptionButton, gbc);
        gbc.gridy++;

        // Lab Reports
        JButton labReportButton = new JButton("Lab Reports");
        labReportButton.setFont(buttonFont);
        labReportButton.addActionListener(e -> new DoctorLabReports(doctorId));
        panel.add(labReportButton, gbc);
        gbc.gridy++;

        // Follow-Up
        JButton followUpButton = new JButton("Follow-Up Schedule");
        followUpButton.setFont(buttonFont);
        followUpButton.addActionListener(e -> new DoctorFollowUpSchedule(doctorId));
        panel.add(followUpButton, gbc);
        gbc.gridy++;

        // Previous Prescriptions
       
        // Logout
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(buttonFont);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        panel.add(logoutButton, gbc);

        setVisible(true);
    }
}
