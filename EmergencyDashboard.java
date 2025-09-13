package gui;

import db.DatabaseConnection;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EmergencyDashboard extends JFrame {

    private JLabel ambulanceCountLabel;
    private JLabel icuOccupancyLabel;
    private DefaultTableModel crisisTableModel;
    private DefaultTableModel bloodBankTableModel;
    private JPanel chartPanel;

    public EmergencyDashboard() {
        setTitle("Emergency Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Emergency.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        // Top Info Labels
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setOpaque(false);
        ambulanceCountLabel = new JLabel("Available Ambulances: ");
        ambulanceCountLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        ambulanceCountLabel.setHorizontalAlignment(SwingConstants.CENTER);

        icuOccupancyLabel = new JLabel("ICU Occupancy: ");
        icuOccupancyLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        icuOccupancyLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topPanel.add(ambulanceCountLabel);
        topPanel.add(icuOccupancyLabel);
        panel.add(topPanel, BorderLayout.NORTH);

        // Center Section: Charts, Blood Bank, Crisis Log
        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 20, 10));
        centerPanel.setOpaque(false);

        chartPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        chartPanel.setOpaque(false);
        centerPanel.add(chartPanel);

        // Blood Bank Table
        String[] bloodColumns = {"Blood Type", "Available", "Urgent", "High Demand"};
        bloodBankTableModel = new DefaultTableModel(bloodColumns, 0);
        JTable bloodBankTable = new JTable(bloodBankTableModel);
        JScrollPane bloodScroll = new JScrollPane(bloodBankTable);
        centerPanel.add(bloodScroll);

        // Crisis Log Table
        String[] crisisColumns = {"ID", "Title", "Description", "Logged At"};
        crisisTableModel = new DefaultTableModel(crisisColumns, 0);
        JTable crisisTable = new JTable(crisisTableModel);
        JScrollPane crisisScroll = new JScrollPane(crisisTable);
        centerPanel.add(crisisScroll);

        panel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Form + Button Section
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setOpaque(false);

        JTextField titleField = new JTextField();
        JTextArea descriptionField = new JTextArea(3, 20);

        formPanel.add(new JLabel("Crisis Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionField));

        JButton addButton = new JButton("Add Crisis Update");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        addButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descriptionField.getText().trim();
            if (title.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both title and description.");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "INSERT INTO daily_crisis (title, description) VALUES (?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, title);
                stmt.setString(2, desc);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Crisis update added.");
                titleField.setText("");
                descriptionField.setText("");
                loadEmergencyData();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding crisis update.");
            }
        });

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        refreshButton.addActionListener(e -> loadEmergencyData());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);

        bottomPanel.add(formPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        loadEmergencyData(); // Initial load
        setVisible(true);
    }

    private void loadEmergencyData() {
        chartPanel.removeAll();

        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // 🚑 Ambulance Data + Chart
            ResultSet rsAmb = stmt.executeQuery("SELECT " +
                    "(SELECT COUNT(*) FROM ambulances WHERE status = 'Available') AS available, " +
                    "(SELECT COUNT(*) FROM ambulances) AS total");
            int availableAmb = 0, totalAmb = 0;
            if (rsAmb.next()) {
                availableAmb = rsAmb.getInt("available");
                totalAmb = rsAmb.getInt("total");
                ambulanceCountLabel.setText("Available Ambulances: " + availableAmb + " / " + totalAmb);
            }

            // 🏥 ICU Data + Chart
            ResultSet rsICU = stmt.executeQuery("SELECT " +
                    "(SELECT COUNT(*) FROM icu_ward WHERE occupied = TRUE) AS occupied, " +
                    "(SELECT COUNT(*) FROM icu_ward) AS total");
            int occupiedICU = 0, totalICU = 0;
            if (rsICU.next()) {
                occupiedICU = rsICU.getInt("occupied");
                totalICU = rsICU.getInt("total");
                int percent = totalICU == 0 ? 0 : (occupiedICU * 100 / totalICU);
                icuOccupancyLabel.setText("ICU Occupancy: " + percent + "%");
            }

            // 📜 Crisis Log Table
            crisisTableModel.setRowCount(0);
            ResultSet rsCrisis = stmt.executeQuery("SELECT * FROM daily_crisis ORDER BY logged_at DESC");
            while (rsCrisis.next()) {
                crisisTableModel.addRow(new Object[]{
                        rsCrisis.getInt("id"),
                        rsCrisis.getString("title"),
                        rsCrisis.getString("description"),
                        rsCrisis.getTimestamp("logged_at")
                });
            }

            // 🩸 Blood Bank Table
            bloodBankTableModel.setRowCount(0);
            ResultSet rsBlood = stmt.executeQuery("SELECT * FROM blood_bank");
            while (rsBlood.next()) {
                bloodBankTableModel.addRow(new Object[]{
                        rsBlood.getString("blood_type"),
                        rsBlood.getBoolean("available") ? "Yes" : "No",
                        rsBlood.getBoolean("urgent") ? "Yes" : "No",
                        rsBlood.getBoolean("high_demand") ? "Yes" : "No"
                });
            }

            // 🧠 Add Pie Charts to Panel
            chartPanel.add(createPieChart("Ambulance Availability", "Available", availableAmb, "Busy", totalAmb - availableAmb));
            chartPanel.add(createPieChart("ICU Bed Occupancy", "Occupied", occupiedICU, "Vacant", totalICU - occupiedICU));

            chartPanel.revalidate();
            chartPanel.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading emergency data.");
        }
    }

    private ChartPanel createPieChart(String title, String key1, int value1, String key2, int value2) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue(key1, value1);
        dataset.setValue(key2, value2);

        JFreeChart chart = ChartFactory.createPieChart(title, dataset, true, true, false);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 14));
        return new ChartPanel(chart);
    }
}
