package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class PatientVisitReport extends JFrame {

    private JComboBox<String> patientComboBox;
    private DefaultTableModel tableModel;
    private DefaultComboBoxModel<String> comboBoxModel;

    // Specialization to default reason mapping
    private final Map<String, String> specializationReasonMap = new HashMap<>();

    public PatientVisitReport() {
        setTitle("Patient Visit Report");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeSpecializationReasonMap();

        BackgroundPanel panel = new BackgroundPanel("PatientVisit.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        JLabel titleLabel = new JLabel("Patient Visit Report", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.setOpaque(false);

        comboBoxModel = new DefaultComboBoxModel<>();
        patientComboBox = new JComboBox<>(comboBoxModel);
        patientComboBox.setFont(new Font("SansSerif", Font.PLAIN, 18));
        topPanel.add(new JLabel("Select Patient:"));
        topPanel.add(patientComboBox);

        JButton loadButton = new JButton("Load Report");
        loadButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        loadButton.addActionListener(e -> loadReport());
        topPanel.add(loadButton);

        panel.add(topPanel, BorderLayout.SOUTH);

        // Table
        String[] columns = {"Doctor Name", "Specialization", "Visit Count", "Reason(s)"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        loadPatients();
        setVisible(true);
    }

    private void initializeSpecializationReasonMap() {
        specializationReasonMap.put("Pediatrician", "Fever, Cold, Cough, Flu");
        specializationReasonMap.put("Dermatologist", "Skin Allergy, Acne, Chemical Treatment");
        specializationReasonMap.put("Cardiologist", "ECG, Blood Pressure, Stress Test");
        specializationReasonMap.put("Orthopedic", "Joint Pain, Bone Fracture, Back Pain");
        specializationReasonMap.put("Neurologist", "Migraine, Seizures, Memory Loss");
        specializationReasonMap.put("ENT Specialist", "Ear Pain, Throat Infection, Sinus");
        specializationReasonMap.put("General Physician", "General Checkup");
        specializationReasonMap.put("Gynecologist", "");
        specializationReasonMap.put("Ophthalmologist", "");
        specializationReasonMap.put("Dentist","");
        // Add more as needed
    }

    private void loadPatients() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, name FROM patients");
            comboBoxModel.removeAllElements();
            while (rs.next()) {
                comboBoxModel.addElement(rs.getInt("id") + " - " + rs.getString("name"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patients.");
        }
    }

    private void loadReport() {
        String selected = (String) patientComboBox.getSelectedItem();
        if (selected == null || selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a patient.");
            return;
        }

        int patientId = Integer.parseInt(selected.split(" - ")[0]);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT d.name AS doctor_name, d.specialization, COUNT(*) AS visits, " +
                         "GROUP_CONCAT(DISTINCT IFNULL(a.reason, '') SEPARATOR ', ') AS reasons " +
                         "FROM appointments a " +
                         "JOIN doctors d ON a.doctor_id = d.id " +
                         "WHERE a.patient_id = ? " +
                         "GROUP BY a.doctor_id, d.specialization, d.name";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                String doctor = rs.getString("doctor_name");
                String specialization = rs.getString("specialization");
                int count = rs.getInt("visits");
                String recordedReasons = rs.getString("reasons");

                // Choose recorded reasons if present, otherwise use default mapped reason
                String reasonDisplay = (recordedReasons == null || recordedReasons.trim().isEmpty())
                        ? specializationReasonMap.getOrDefault(specialization, "General Checkup")
                        : recordedReasons;

                tableModel.addRow(new Object[]{doctor, specialization, count, reasonDisplay});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading visit report.");
        }
    }
}
