package gui;

import db.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class FollowUpReminder extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public FollowUpReminder() {
        setTitle("Follow-Up Reminders");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel mainPanel = new BackgroundPanel("FollowUp.jpg");
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table
        String[] columns = {"Appointment ID", "Patient Name", "Doctor Name", "Follow-Up Date"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton showButton = new JButton("Show Upcoming Follow-Ups");
        showButton.addActionListener(e -> loadUpcomingFollowUps());

        JButton sendButton = new JButton("Send Reminder");
        sendButton.addActionListener(e -> sendReminder());

        buttonPanel.add(showButton);
        buttonPanel.add(sendButton);
        panel.add(buttonPanel, BorderLayout.NORTH);

        add(panel);
        setVisible(true);
    }

    private void loadUpcomingFollowUps() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT a.id, p.name AS patient_name, d.name AS doctor_name, a.follow_up_date " +
                         "FROM appointments a " +
                         "JOIN patients p ON a.patient_id = p.id " +
                         "JOIN doctors d ON a.doctor_id = d.id " +
                         "WHERE a.follow_up_date BETWEEN ? AND ?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setDate(2, Date.valueOf(LocalDate.now().plusDays(7)));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getDate("follow_up_date")
                };
                model.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading upcoming follow-ups.");
        }
    }

    private void sendReminder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a follow-up to send a reminder.");
            return;
        }

        String patient = (String) model.getValueAt(row, 1);
        String doctor = (String) model.getValueAt(row, 2);
        String followUpDate = model.getValueAt(row, 3).toString();

        JOptionPane.showMessageDialog(this,
                "Reminder sent:\nPatient: " + patient +
                "\nDoctor: " + doctor +
                "\nFollow-Up Date: " + followUpDate);
    }
}
