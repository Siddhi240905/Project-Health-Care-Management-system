
package gui;

import db.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LabReportUploader extends JFrame {

    private int labTechnicianId;

    public LabReportUploader(int labTechnicianId) {
        this.labTechnicianId = labTechnicianId;
        setTitle("Upload Lab Test Reports");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Dashboard.jpg");
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel idLabel = new JLabel("Request ID:");
        JTextField idField = new JTextField(20);
        JLabel resultLabel = new JLabel("Test Result:");
        JTextArea resultArea = new JTextArea(5, 20);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        JButton uploadBtn = new JButton("Upload Report");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(idLabel, gbc);
        gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(resultLabel, gbc);
        gbc.gridx = 1; panel.add(scrollPane, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(uploadBtn, gbc);

        uploadBtn.addActionListener(e -> {
            String requestId = idField.getText().trim();
            String result = resultArea.getText().trim();
            if (requestId.isEmpty() || result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "UPDATE lab_requests SET result=?, status='Completed', technician_id=? WHERE id=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, result);
                stmt.setInt(2, labTechnicianId);
                stmt.setInt(3, Integer.parseInt(requestId));
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Report uploaded successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to upload. Check request ID.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        setContentPane(panel);
        setVisible(true);
    }
}
