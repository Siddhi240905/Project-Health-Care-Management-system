package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class PrescriptionManager extends JFrame {

    private int doctorId;
    private JComboBox<String> patientComboBox;
    private DefaultTableModel prevRxModel;
    private JTable prevRxTable;
    private JTextArea symptomsArea, diagnosisArea, medicationArea;

    public PrescriptionManager(int doctorId) {
        this.doctorId = doctorId;
        setTitle("Manage Prescriptions");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundPanel panel = new BackgroundPanel("Prescription.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        // Top Section
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectPanel.setOpaque(false);
        selectPanel.add(new JLabel("Select Patient:"));
        patientComboBox = new JComboBox<>();
        patientComboBox.addActionListener(e -> loadPrevious());
        selectPanel.add(patientComboBox);
        top.add(selectPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setOpaque(false);
        inputPanel.add(new JLabel("Symptoms:"));
        symptomsArea = new JTextArea(3, 30);
        inputPanel.add(new JScrollPane(symptomsArea));
        inputPanel.add(new JLabel("Diagnosis:"));
        diagnosisArea = new JTextArea(3, 30);
        inputPanel.add(new JScrollPane(diagnosisArea));
        inputPanel.add(new JLabel("Medication:"));
        medicationArea = new JTextArea(3, 30);
        inputPanel.add(new JScrollPane(medicationArea));
        top.add(inputPanel, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        // Table for Previous Prescriptions
        String[] columns = {"ID", "Date", "Symptoms", "Diagnosis", "Medication"};
        prevRxModel = new DefaultTableModel(columns, 0);
        prevRxTable = new JTable(prevRxModel);
        panel.add(new JScrollPane(prevRxTable), BorderLayout.CENTER);

        // Save Button
        JButton saveButton = new JButton("Save Prescription");
        saveButton.addActionListener(this::savePrescription);
        panel.add(saveButton, BorderLayout.SOUTH);

        loadPatients();
        setVisible(true);
    }

    private void loadPatients() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT DISTINCT p.id, p.name FROM appointments a " +
                         "JOIN patients p ON a.patient_id = p.id " +
                         "WHERE a.doctor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            patientComboBox.removeAllItems();
            while (rs.next()) {
                patientComboBox.addItem(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patients.");
        }
    }

    private void loadPrevious() {
        String sel = (String) patientComboBox.getSelectedItem();
        if (sel == null) return;
        int pid = Integer.parseInt(sel.split(" - ")[0]);
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT pr.id, pr.date, pr.symptoms, pr.diagnosis, pr.medication " +
                         "FROM prescriptions pr JOIN appointments a ON pr.appointment_id = a.id " +
                         "WHERE a.doctor_id = ? AND a.patient_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            stmt.setInt(2, pid);
            ResultSet rs = stmt.executeQuery();

            prevRxModel.setRowCount(0);
            while (rs.next()) {
                prevRxModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getDate("date"),
                        rs.getString("symptoms"),
                        rs.getString("diagnosis"),
                        rs.getString("medication")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading prescriptions.");
        }
    }

    private void savePrescription(ActionEvent e) {
        String sel = (String) patientComboBox.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Select a patient.");
            return;
        }
        int pid = Integer.parseInt(sel.split(" - ")[0]);
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement st2 = conn.prepareStatement(
                    "SELECT id FROM appointments WHERE doctor_id = ? AND patient_id = ? ORDER BY appointment_date DESC LIMIT 1");
            st2.setInt(1, doctorId);
            st2.setInt(2, pid);
            ResultSet rs2 = st2.executeQuery();
            if (!rs2.next()) {
                JOptionPane.showMessageDialog(this, "No appointment found.");
                return;
            }
            int apptId = rs2.getInt("id");

            PreparedStatement st3 = conn.prepareStatement(
                    "INSERT INTO prescriptions (appointment_id, date, symptoms, diagnosis, medication) VALUES (?, NOW(), ?, ?, ?)");
            st3.setInt(1, apptId);
            st3.setString(2, symptomsArea.getText().trim());
            st3.setString(3, diagnosisArea.getText().trim());
            st3.setString(4, medicationArea.getText().trim());
            st3.executeUpdate();

            JOptionPane.showMessageDialog(this, "Prescription saved.");
            loadPrevious();
            symptomsArea.setText("");
            diagnosisArea.setText("");
            medicationArea.setText("");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving prescription.");
        }
    }
}
