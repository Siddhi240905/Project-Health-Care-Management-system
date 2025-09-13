package gui;

import db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class DoctorManagement extends JFrame {

    private JTextField nameField, specializationField, contact_numberField, usernameField;
    private JPasswordField passwordField;
    private DefaultTableModel tableModel;
    private JTable table;

    public DoctorManagement() {
        setTitle("Doctor Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new BackgroundPanel("Doctor.jpg");
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(panel);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 15));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Doctor Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Specialization:"));
        specializationField = new JTextField();
        formPanel.add(specializationField);

        formPanel.add(new JLabel("contact_number:"));
        contact_numberField = new JTextField();
        formPanel.add(contact_numberField);

        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        JButton addButton = new JButton("Add Doctor");
        addButton.addActionListener(e -> addDoctor());
        formPanel.add(addButton);

        JButton refreshButton = new JButton("Refresh Table");
        refreshButton.addActionListener(e -> loadDoctors());
        formPanel.add(refreshButton);

        panel.add(formPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Specialization", "contact_number", "Username"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Delete Button
        JButton deleteButton = new JButton("Delete Selected Doctor");
        deleteButton.addActionListener(e -> deleteDoctor());
        panel.add(deleteButton, BorderLayout.SOUTH);

        loadDoctors();
        setVisible(true);
    }

    private void addDoctor() {
        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();
        String contact_number = contact_numberField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (name.isEmpty() || specialization.isEmpty() || contact_number.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO doctors (name, specialization, contact_number, username, password) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, specialization);
            stmt.setString(3, contact_number);
            stmt.setString(4, username);
            stmt.setString(5, password);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor added successfully.");
            clearFields();
            loadDoctors();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding doctor.");
        }
    }

    private void clearFields() {
        nameField.setText("");
        specializationField.setText("");
        contact_numberField.setText("");
        usernameField.setText("");
        passwordField.setText("");
    }

    private void loadDoctors() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, name, specialization, contact_number, username FROM doctors";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            tableModel.setRowCount(0);
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("specialization"));
                row.add(rs.getString("contact_number"));
                row.add(rs.getString("username"));
                tableModel.addRow(row);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctors.");
        }
    }

    private void deleteDoctor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM doctors WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor deleted successfully.");
            loadDoctors();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting doctor.");
        }
    }
}
