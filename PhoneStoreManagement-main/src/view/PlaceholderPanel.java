package view;

import javax.swing.*;
import java.awt.*;

public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String title, String description) {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(new Color(30, 80, 160));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));

        JTextArea txtDescription = new JTextArea(description);
        txtDescription.setFont(new Font("Arial", Font.PLAIN, 18));
        txtDescription.setForeground(Color.DARK_GRAY);
        txtDescription.setBackground(new Color(245, 247, 250));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setEditable(false);
        txtDescription.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        add(lblTitle, BorderLayout.NORTH);
        add(txtDescription, BorderLayout.CENTER);
    }
}