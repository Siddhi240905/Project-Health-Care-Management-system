package gui;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String imagePath) {
        try {
            // ✅ This works when resources folder is set as source
            ImageIcon icon = new ImageIcon(getClass().getResource("/" + imagePath));
            backgroundImage = icon.getImage();
        } catch (Exception e) {
            System.err.println("❌ Could not load background image: " + imagePath);
            e.printStackTrace();
        }
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            setBackground(Color.LIGHT_GRAY); // fallback
        }
    }
}
