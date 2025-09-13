
package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AssignedLabRequests extends JFrame {

    public AssignedLabRequests(int labTechnicianId) {
        setTitle("Lab Test Requests");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        DefaultTableModel model = new DefaultTableModel(new String[]{
            "Request ID", "Patient ID", "Test Name", "Date", "Status"
        }, 0);

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, patient_id, test_name, request_date, status FROM lab_requests WHERE doctor_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, labTechnicianId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("patient_id"),
                    rs.getString("test_name"),
                    rs.getDate("request_date"),
                    rs.getString("status")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching requests: " + ex.getMessage());
        }

        add(scrollPane);
        setVisible(true);
    }
}
