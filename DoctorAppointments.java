package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DoctorAppointments extends JFrame {

    public DoctorAppointments(int doctorId) {
        setTitle("Doctor Appointments");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("DoctorAppointments.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        JLabel title = new JLabel("My Appointments", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Patient Name", "Appointment Date", "Follow-Up", "Reason"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT p.name, a.appointment_date, a.follow_up_date, a.reason " +
                         "FROM appointments a JOIN patients p ON a.patient_id = p.id " +
                         "WHERE a.doctor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getDate("appointment_date"),
                        rs.getDate("follow_up_date"),
                        rs.getString("reason")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setVisible(true);
    }
}
