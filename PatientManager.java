package gui;

import db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PatientManager extends JFrame {
    JTextField nameField, ageField, genderField, addressField, contactField;

    public PatientManager() {
        setTitle("Patient Management");
        setSize(400, 400);
        setLocationRelativeTo(null);

        BackgroundPanel panel = new BackgroundPanel("/Patient.jpg");
        panel.setLayout(new GridLayout(6, 2, 10, 10));
        setContentPane(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        nameField = new JTextField();
        ageField = new JTextField();
        genderField = new JTextField();
        addressField = new JTextField();
        contactField = new JTextField();

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> savePatient());

        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Age:")); panel.add(ageField);
        panel.add(new JLabel("Gender:")); panel.add(genderField);
        panel.add(new JLabel("Address:")); panel.add(addressField);
        panel.add(new JLabel("Contact:")); panel.add(contactField);
        panel.add(new JLabel("")); panel.add(saveBtn);
    }

    private void savePatient() {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO patients (name, age, gender, address, contact) VALUES (?, ?, ?, ?, ?)");
            pst.setString(1, nameField.getText());
            pst.setInt(2, Integer.parseInt(ageField.getText()));
            pst.setString(3, genderField.getText());
            pst.setString(4, addressField.getText());
            pst.setString(5, contactField.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient Added Successfully");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
