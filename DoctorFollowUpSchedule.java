package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DoctorFollowUpSchedule extends JFrame {

    private int doctorId;

    public DoctorFollowUpSchedule(int doctorId) {
        this.doctorId = doctorId;

        setTitle("My Follow-Up Appointments");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("FollowUp.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        JLabel titleLabel = new JLabel("My Follow-Up Appointments", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.NORTH);

        // Table setup
        String[] columns = {"Patient Name", "Appointment Date", "Follow-Up Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load data
        loadFollowUps(model);

        setVisible(true);
    }

    private void loadFollowUps(DefaultTableModel model) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT p.name AS patient_name, a.appointment_date, a.follow_up_date " +
                           "FROM appointments a " +
                           "JOIN patients p ON a.patient_id = p.id " +
                           "WHERE a.doctor_id = ? AND a.follow_up_date IS NOT NULL " +
                           "ORDER BY a.follow_up_date ASC";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();

            model.setRowCount(0); // Clear table

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("patient_name"),
                        rs.getDate("appointment_date"),
                        rs.getDate("follow_up_date")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading follow-up data.");
        }
    }
}
