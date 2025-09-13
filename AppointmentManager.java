package gui;

import db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AppointmentManager extends JFrame {
    JTextField patientIdField, doctorIdField, dateField, timeField;

    public AppointmentManager() {
        setTitle("Appointment Scheduler");
        setSize(400, 300);
        setLocationRelativeTo(null);

        BackgroundPanel panel = new BackgroundPanel("/Appointment.jpg");
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        setContentPane(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        patientIdField = new JTextField();
        doctorIdField = new JTextField();
        dateField = new JTextField();
        timeField = new JTextField();

        JButton saveBtn = new JButton("Schedule");
        saveBtn.addActionListener(e -> saveAppointment());

        panel.add(new JLabel("Patient ID:")); panel.add(patientIdField);
        panel.add(new JLabel("Doctor ID:")); panel.add(doctorIdField);
        panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(dateField);
        panel.add(new JLabel("Time (HH:MM:SS):")); panel.add(timeField);
        panel.add(new JLabel("")); panel.add(saveBtn);
    }

    private void saveAppointment() {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO appointments (patient_id, doctor_id, date, time) VALUES (?, ?, ?, ?)");
            pst.setInt(1, Integer.parseInt(patientIdField.getText()));
            pst.setInt(2, Integer.parseInt(doctorIdField.getText()));
            pst.setString(3, dateField.getText());
            pst.setString(4, timeField.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Appointment Scheduled Successfully");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
