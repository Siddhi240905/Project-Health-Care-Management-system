package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DoctorPatientRecords extends JFrame {

    public DoctorPatientRecords(int doctorId) {
        setTitle("Patient Records");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Doctor.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        setContentPane(panel);

        JLabel title = new JLabel("My Patients", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Patient Name", "Age", "Gender", "Blood Group", "Last Visit"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT DISTINCT p.name, p.age, p.gender, p.blood_group, MAX(a.appointment_date) AS last_visit " +
                         "FROM appointments a JOIN patients p ON a.patient_id = p.id " +
                         "WHERE a.doctor_id = ? GROUP BY p.id";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("blood_group"),
                        rs.getDate("last_visit")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setVisible(true);
    }
}
