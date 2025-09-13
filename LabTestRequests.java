
package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LabTestRequests extends JFrame {

    private int labTechnicianId;

    public LabTestRequests(int labTechnicianId) {
        this.labTechnicianId = labTechnicianId;
        setTitle("View Lab Test Requests");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Dashboard.jpg");
        panel.setLayout(new BorderLayout());

        String[] columns = {"Request ID", "Patient Name", "Test Type", "Requested Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, patient_name, test_type, request_date, status FROM lab_requests WHERE status='Pending'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("patient_name"),
                    rs.getString("test_type"),
                    rs.getDate("request_date"),
                    rs.getString("status")
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        setContentPane(panel);
        setVisible(true);
    }
}
