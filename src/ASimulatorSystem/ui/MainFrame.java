package ASimulatorSystem.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public CardLayout cardLayout;
    public JPanel mainPanel;

    public MainFrame() {
        setTitle("Muheza Bank — ATM & Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(800, 580));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(244, 246, 249));

        // Register screens that don't need credentials
        mainPanel.add(new Login(this),  "Login");
        mainPanel.add(new Signup(this), "Signup");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    public static void main(String[] args) {
        // Apply FlatLaf theme with Muheza Bank colour customizations
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("FlatLaf init failed — falling back to system L&F");
        }

        // Token overrides for the colour palette
        UIManager.put("Button.background",          new Color(27, 79, 114));
        UIManager.put("Button.foreground",           Color.WHITE);
        UIManager.put("Button.focusedBackground",   new Color(21, 67, 96));
        UIManager.put("Component.arc",               8);
        UIManager.put("TextComponent.arc",           8);
        UIManager.put("PasswordField.arc",           8);
        UIManager.put("TabbedPane.tabArc",           8);
        UIManager.put("TabbedPane.selectedBackground", new Color(27, 79, 114));
        UIManager.put("TabbedPane.selectedForeground", Color.WHITE);

        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
