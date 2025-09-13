package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DoctorLabReports extends JFrame {

    private int userId;

    public DoctorLabReports(int userId) {
        this.userId = userId;
        setTitle("Lab Reports for My Patients");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Lab Reports for My Patients", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(180, 180, 180));
        titleLabel.setPreferredSize(new Dimension(100, 60));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columnNames = {"Patient Name", "Report Type", "Result", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        loadLabReports(tableModel);

        add(panel);
        setVisible(true);
    }

    private void loadLabReports(DefaultTableModel tableModel) {
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/healthcare", "root", "Siddhie@2409");
             PreparedStatement stmt = con.prepareStatement(
                     "SELECT p.name AS patient_name, lr.test_type, lr.result, lr.status " +
                     "FROM lab_reports lr " +
                     "JOIN patients p ON lr.patient_id = p.id " +
                     "WHERE lr.assigned_to = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String patientName = rs.getString("patient_name");
                String reportType = rs.getString("test_type");
                String result = rs.getString("result");
                String status = rs.getString("status");

                tableModel.addRow(new Object[]{patientName, reportType, result, status});
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading lab reports: " + e.getMessage());
        }
    }
}
