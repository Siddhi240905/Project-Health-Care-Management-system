package gui;

import db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DoctorManager extends JFrame {
    JTextField nameField, specializationField, contact_numberField;

    public DoctorManager() {
        setTitle("Doctor Management");
        setSize(400, 300);
        setLocationRelativeTo(null);

        BackgroundPanel panel = new BackgroundPanel("/Doctor.jpg");
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        setContentPane(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        nameField = new JTextField();
        specializationField = new JTextField();
        contact_numberField = new JTextField();

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveDoctor());

        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Specialization:")); panel.add(specializationField);
        panel.add(new JLabel("contact_number:")); panel.add(contact_numberField);
        panel.add(new JLabel("")); panel.add(saveBtn);
    }

    private void saveDoctor() {
        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO doctors (name, specialization, contact_number) VALUES (?, ?, ?)");
            pst.setString(1, nameField.getText());
            pst.setString(2, specializationField.getText());
            pst.setString(3, contact_numberField.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Doctor Added Successfully");
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
