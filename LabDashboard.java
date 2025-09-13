package gui;

import javax.swing.*;
import java.awt.*;

public class LabDashboard extends JFrame {

    private int labTechnicianId;

    public LabDashboard(int labTechnicianId) {
        this.labTechnicianId = labTechnicianId;

        setTitle("Lab Technician Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Background image panel
        BackgroundPanel background = new BackgroundPanel("Dashboard.jpg");
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        // Layout settings
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        Font buttonFont = new Font("SansSerif", Font.BOLD, 22);
        Dimension buttonSize = new Dimension(300, 50);

        // Button 1: Request Lab Test
        JButton requestTestBtn = new JButton("Request Lab Test");
        requestTestBtn.setFont(buttonFont);
        requestTestBtn.setPreferredSize(buttonSize);
        requestTestBtn.addActionListener(e -> new LabTestRequestForm(labTechnicianId));
        background.add(requestTestBtn, gbc);
        gbc.gridy++;

        // Button 2: Assigned Test Requests (renamed)
        JButton assignedTestsBtn = new JButton("Assigned Test Requests");
        assignedTestsBtn.setFont(buttonFont);
        assignedTestsBtn.setPreferredSize(buttonSize);
        assignedTestsBtn.addActionListener(e -> new AssignedLabRequests(labTechnicianId));
        background.add(assignedTestsBtn, gbc);
        gbc.gridy++;

        // Button 3: Upload Test Reports
        JButton uploadReportsBtn = new JButton("Upload Test Reports");
        uploadReportsBtn.setFont(buttonFont);
        uploadReportsBtn.setPreferredSize(buttonSize);
        uploadReportsBtn.addActionListener(e -> new LabReportUploader(labTechnicianId));
        background.add(uploadReportsBtn, gbc);
        gbc.gridy++;

        // Button 4: View Completed Reports
        JButton completedReportsBtn = new JButton("View Completed Reports");
        completedReportsBtn.setFont(buttonFont);
        completedReportsBtn.setPreferredSize(buttonSize);
        completedReportsBtn.addActionListener(e -> new CompletedLabReports(labTechnicianId));
        background.add(completedReportsBtn, gbc);
        gbc.gridy++;

        // Button 5: Logout
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(buttonFont);
        logoutBtn.setPreferredSize(buttonSize);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        background.add(logoutBtn, gbc);

        setVisible(true);
    }
}
