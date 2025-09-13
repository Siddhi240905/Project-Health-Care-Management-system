package gui;

import db.DatabaseConnection;
import utils.EmergencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

public class AppointmentManagement extends JFrame {

    private JComboBox<String> patientBox, doctorBox;
    private JTextField appointmentDateField, followUpDateField, reasonField;
    private JCheckBox emergencyBox, criticalBox;
    private DefaultTableModel tableModel;
    private HashMap<String, Integer> patientMap = new HashMap<>();
    private HashMap<String, Integer> doctorMap = new HashMap<>();

    public AppointmentManagement() {
        setTitle("Appointment Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new BackgroundPanel("Appointment.jpg");
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 15, 15));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Select Patient:"));
        patientBox = new JComboBox<>();
        formPanel.add(patientBox);

        formPanel.add(new JLabel("Select Doctor:"));
        doctorBox = new JComboBox<>();
        formPanel.add(doctorBox);

        formPanel.add(new JLabel("Appointment Date (YYYY-MM-DD):"));
        appointmentDateField = new JTextField();
        formPanel.add(appointmentDateField);

        formPanel.add(new JLabel("Follow-Up Date (YYYY-MM-DD):"));
        followUpDateField = new JTextField();
        formPanel.add(followUpDateField);

        formPanel.add(new JLabel("Reason for Visit:"));
        reasonField = new JTextField();
        formPanel.add(reasonField);

        emergencyBox = new JCheckBox("Emergency Case");
        emergencyBox.setOpaque(false);
        formPanel.add(emergencyBox);

        criticalBox = new JCheckBox("Critical Condition");
        criticalBox.setOpaque(false);
        formPanel.add(criticalBox);

        JButton addButton = new JButton("Book Appointment");
        addButton.addActionListener(e -> addAppointment());
        formPanel.add(addButton);

        JButton refreshButton = new JButton("Refresh Appointments");
        refreshButton.addActionListener(e -> loadAppointments());
        formPanel.add(refreshButton);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Patient", "Doctor", "Date", "Follow-Up", "Reason", "Emergency", "Critical"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        setContentPane(mainPanel);

        loadPatientsAndDoctors();
        loadAppointments();
        setVisible(true);
    }

    private void loadPatientsAndDoctors() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // Load patients
            ResultSet rs = stmt.executeQuery("SELECT id, name FROM patients");
            patientBox.removeAllItems();
            patientMap.clear();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                patientBox.addItem(name);
                patientMap.put(name, id);
            }

            // Load doctors
            rs = stmt.executeQuery("SELECT id, name FROM doctors");
            doctorBox.removeAllItems();
            doctorMap.clear();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                doctorBox.addItem(name);
                doctorMap.put(name, id);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patient/doctor lists.");
        }
    }

    private void addAppointment() {
        String patientName = (String) patientBox.getSelectedItem();
        String doctorName = (String) doctorBox.getSelectedItem();
        String appointmentDate = appointmentDateField.getText().trim();
        String followUpDate = followUpDateField.getText().trim();
        String reason = reasonField.getText().trim();
        boolean isEmergency = emergencyBox.isSelected();
        boolean isCritical = criticalBox.isSelected();

        if (patientName == null || doctorName == null || appointmentDate.isEmpty() || reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            int patientId = patientMap.get(patientName);
            int doctorId = doctorMap.get(doctorName);

            String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, follow_up_date, reason, is_emergency, is_critical) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.setDate(3, Date.valueOf(appointmentDate));
            stmt.setString(4, followUpDate.isEmpty() ? null : followUpDate);
            stmt.setString(5, reason);
            stmt.setBoolean(6, isEmergency);
            stmt.setBoolean(7, isCritical);
            stmt.executeUpdate();

            // Emergency Handling
            if (isEmergency) {
                EmergencyUtils.assignAmbulance(patientId, doctorId);
            }
            if (isCritical) {
                EmergencyUtils.admitToICU(patientId, doctorId);
            }

            // Always update blood bank (for demo: assumes A+)
            EmergencyUtils.updateBloodBank("A+", isCritical ? "high_demand" : (isEmergency ? "urgent" : "available"));

            JOptionPane.showMessageDialog(this, "Appointment booked successfully.");
            clearFields();
            loadAppointments();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error booking appointment: " + ex.getMessage());
        }
    }

    private void clearFields() {
        appointmentDateField.setText("");
        followUpDateField.setText("");
        reasonField.setText("");
        emergencyBox.setSelected(false);
        criticalBox.setSelected(false);
    }

    private void loadAppointments() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT a.id, p.name AS patient, d.name AS doctor, a.appointment_date, a.follow_up_date, " +
                         "a.reason, a.is_emergency, a.is_critical " +
                         "FROM appointments a " +
                         "JOIN patients p ON a.patient_id = p.id " +
                         "JOIN doctors d ON a.doctor_id = d.id " +
                         "ORDER BY a.appointment_date DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("patient"),
                        rs.getString("doctor"),
                        rs.getDate("appointment_date"),
                        rs.getString("follow_up_date"),
                        rs.getString("reason"),
                        rs.getBoolean("is_emergency") ? "Yes" : "No",
                        rs.getBoolean("is_critical") ? "Yes" : "No"
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointments.");
        }
    }
}
