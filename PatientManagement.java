package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class PatientManagement extends JFrame {

    private JTextField nameField, ageField, genderField, contactField, bloodGroupField;
    private DefaultTableModel tableModel;
    private JTable table;

    public PatientManagement() {
        setTitle("Patient Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new BackgroundPanel("Patient.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 15));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Age:"));
        ageField = new JTextField();
        formPanel.add(ageField);

        formPanel.add(new JLabel("Gender:"));
        genderField = new JTextField();
        formPanel.add(genderField);

        formPanel.add(new JLabel("Contact:"));
        contactField = new JTextField();
        formPanel.add(contactField);

        formPanel.add(new JLabel("Blood Group:"));
        bloodGroupField = new JTextField();
        formPanel.add(bloodGroupField);

        JButton addButton = new JButton("Add Patient");
        addButton.addActionListener(e -> addPatient());
        formPanel.add(addButton);

        JButton refreshButton = new JButton("Refresh Table");
        refreshButton.addActionListener(e -> loadPatients());
        formPanel.add(refreshButton);

        panel.add(formPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"S.No", "ID", "Name", "Age", "Gender", "Contact", "Blood Group"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons Panel (South)
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton deleteButton = new JButton("Delete Selected Patient");
        deleteButton.addActionListener(e -> deletePatient());
        southPanel.add(deleteButton);

        JButton generateCardBtn = new JButton("Generate Health Card");
        generateCardBtn.addActionListener(e -> generateHealthCard());
        southPanel.add(generateCardBtn);

        panel.add(southPanel, BorderLayout.SOUTH);

        loadPatients();
        setVisible(true);
    }

    private void addPatient() {
        String name = nameField.getText().trim();
        String age = ageField.getText().trim();
        String gender = genderField.getText().trim();
        String contact = contactField.getText().trim();
        String bloodGroup = bloodGroupField.getText().trim();

        if (name.isEmpty() || age.isEmpty() || gender.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO patients (name, age, gender, contact, blood_group) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, Integer.parseInt(age));
            stmt.setString(3, gender);
            stmt.setString(4, contact);
            stmt.setString(5, bloodGroup);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Patient added successfully.");
            clearFields();
            loadPatients();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding patient.");
        }
    }

    private void deletePatient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.");
            return;
        }

        int patientId = (int) tableModel.getValueAt(selectedRow, 1); // ID is in column 1

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM patients WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Patient deleted successfully.");
            loadPatients();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting patient.");
        }
    }

    private void generateHealthCard() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient from the table.");
            return;
        }

        String patientId = String.valueOf(tableModel.getValueAt(selectedRow, 1));
        String name = String.valueOf(tableModel.getValueAt(selectedRow, 2));
        String age = String.valueOf(tableModel.getValueAt(selectedRow, 3));
        String gender = String.valueOf(tableModel.getValueAt(selectedRow, 4));
        String contact = String.valueOf(tableModel.getValueAt(selectedRow, 5));
        String bloodGroup = String.valueOf(tableModel.getValueAt(selectedRow, 6));

        // Format DOB from age for now (optional)
        String dob = "N/A"; // you can modify this if DOB is available

        new HealthCardViewer(patientId, name, contact, dob, bloodGroup);
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        genderField.setText("");
        contactField.setText("");
        bloodGroupField.setText("");
    }

    private void loadPatients() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM patients";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            tableModel.setRowCount(0);
            int serialNo = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(serialNo++);
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getInt("age"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("contact"));
                row.add(rs.getString("blood_group"));
                tableModel.addRow(row);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patients.");
        }
    }
}
