package gui;

import db.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
 
public class LabTestRequestForm extends JFrame {

    private int labTechnicianId;

    public LabTestRequestForm(int labTechnicianId) {
        this.labTechnicianId = labTechnicianId;

        setTitle("Request New Lab Test");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255)); // light background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel patientIdLabel = new JLabel("Patient ID:");
        JTextField patientIdField = new JTextField(20);
        JLabel doctorIdLabel = new JLabel("Doctor ID:");
        JTextField doctorIdField = new JTextField(20);
        JLabel testNameLabel = new JLabel("Test Name:");
        JTextField testNameField = new JTextField(20);

        JButton submitButton = new JButton("Submit Request");
        submitButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        submitButton.addActionListener(e -> {
            String patientText = patientIdField.getText().trim();
            String doctorText = doctorIdField.getText().trim();
            String testName = testNameField.getText().trim();

            if (patientText.isEmpty() || doctorText.isEmpty() || testName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int patientId, doctorId;
            try {
                patientId = Integer.parseInt(patientText);
                doctorId = Integer.parseInt(doctorText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Patient ID and Doctor ID must be valid numbers.", "Format Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
            	PreparedStatement stmt = conn.prepareStatement(
            		    "INSERT INTO lab_requests (patient_id, doctor_id, test_name, request_date, status, lab_technician_id) VALUES (?, ?, ?, NOW(), ?, ?)"
            		);
            		stmt.setInt(1, patientId);
            		stmt.setInt(2, doctorId);
            		stmt.setString(3, testName);
            		stmt.setString(4, "Pending");
            		stmt.setInt(5, labTechnicianId); // <-- ✅ include this!

                int result = stmt.executeUpdate();

                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Lab Test Request Submitted Successfully!");
                    patientIdField.setText("");
                    doctorIdField.setText("");
                    testNameField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to submit request. Try again.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(patientIdLabel, gbc);
        gbc.gridx = 1;
        panel.add(patientIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(doctorIdLabel, gbc);
        gbc.gridx = 1;
        panel.add(doctorIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(testNameLabel, gbc);
        gbc.gridx = 1;
        panel.add(testNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(submitButton, gbc);

        add(panel);
        setVisible(true);
    }
}
