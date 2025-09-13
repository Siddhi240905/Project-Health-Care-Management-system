
package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CompletedLabReports extends JFrame {

    private int labTechnicianId;

    public CompletedLabReports(int labTechnicianId) {
        this.labTechnicianId = labTechnicianId;
        setTitle("Completed Lab Reports");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Dashboard.jpg");
        panel.setLayout(new BorderLayout());

        String[] columns = {"Report ID", "Patient Name", "Test Type", "Result", "Completed Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, patient_name, test_type, result, completed_at FROM lab_requests WHERE status='Completed' AND technician_id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, labTechnicianId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("patient_name"),
                    rs.getString("test_type"),
                    rs.getString("result"),
                    rs.getDate("completed_at")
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
