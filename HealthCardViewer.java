package gui;

import utils.QRCodeUtils;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class HealthCardViewer extends JFrame {

    public HealthCardViewer(String patientId, String name, String contact, String dob, String bloodGroup) {
        setTitle("Patient Health Card");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("SansSerif", Font.BOLD, 16);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Patient ID:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(patientId), gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(name), gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(contact), gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(dob), gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Blood Group:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(bloodGroup), gbc);

        try {
            String qrText = patientId + ";" + name + ";" + contact + ";" + dob + ";" + bloodGroup;
            String filePath = "resources/qrcodes/" + patientId + ".png";
            new File("resources/qrcodes").mkdirs(); // Ensure dir exists
            QRCodeUtils.generateQRCode(qrText, filePath);

            gbc.gridx = 0; gbc.gridy++;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            ImageIcon qrIcon = new ImageIcon(filePath);
            JLabel qrLabel = new JLabel(new ImageIcon(qrIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
            panel.add(qrLabel, gbc);

        } catch (Exception e) {
            e.printStackTrace();
        }

        add(panel);
        setVisible(true);
    }
}
