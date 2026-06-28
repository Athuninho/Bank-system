package ASimulatorSystem.ui;

import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Login extends JPanel {

    private final MainFrame mainFrame;
    private RoundedTextField tfCardNum;
    private JPasswordField pfPin;

    public Login(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());

        // ── Left Branding Panel ──────────────────────────────────────
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(27, 79, 114));
        left.setPreferredSize(new Dimension(340, 0));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);

        JLabel logo = new JLabel("🏦", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel("Muheza Bank");
        name.setFont(new Font("Segoe UI", Font.BOLD, 26));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tag = new JLabel("<html><center>Banking Made Simple</center></html>", SwingConstants.CENTER);
        tag.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        tag.setForeground(new Color(200, 230, 255));
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("<html><center>Muheza Bank — Serving Kenya since 2024</center></html>", SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(new Color(160, 200, 240));
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        brand.add(Box.createVerticalGlue());
        brand.add(logo);
        brand.add(Box.createRigidArea(new Dimension(0, 14)));
        brand.add(name);
        brand.add(Box.createRigidArea(new Dimension(0, 8)));
        brand.add(tag);
        brand.add(Box.createRigidArea(new Dimension(0, 6)));
        brand.add(note);
        brand.add(Box.createVerticalGlue());

        left.add(brand);

        // ── Right Login Form ─────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(new Color(244, 246, 249));
        right.setBorder(new EmptyBorder(40, 50, 40, 50));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 0, 10, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(new Color(26, 26, 46));
        g.gridy = 0; right.add(welcome, g);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(Color.GRAY);
        g.gridy = 1; right.add(sub, g);

        g.insets = new Insets(6, 0, 2, 0);
        g.gridy = 2; right.add(fieldLabel("Card Number"), g);
        g.insets = new Insets(2, 0, 10, 0);
        tfCardNum = new RoundedTextField();
        tfCardNum.setPreferredSize(new Dimension(280, 38));
        g.gridy = 3; right.add(tfCardNum, g);

        g.insets = new Insets(6, 0, 2, 0);
        g.gridy = 4; right.add(fieldLabel("ATM PIN"), g);
        g.insets = new Insets(2, 0, 20, 0);
        pfPin = new JPasswordField();
        pfPin.setPreferredSize(new Dimension(280, 38));
        pfPin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g.gridy = 5; right.add(pfPin, g);

        g.insets = new Insets(4, 0, 4, 0);
        RoundedButton btnLogin = new RoundedButton("Login →");
        btnLogin.setPreferredSize(new Dimension(280, 42));
        btnLogin.addActionListener(e -> doLogin());
        g.gridy = 6; right.add(btnLogin, g);

        // Allow pressing Enter to login
        pfPin.addActionListener(e -> doLogin());

        RoundedButton btnSignup = new RoundedButton("Open New Account");
        btnSignup.setPreferredSize(new Dimension(280, 42));
        btnSignup.setFillColor(new Color(39, 174, 96));
        btnSignup.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Signup"));
        g.gridy = 7; right.add(btnSignup, g);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(60, 60, 80));
        return lbl;
    }

    private void doLogin() {
        String card = tfCardNum.getText().trim();
        String pin  = new String(pfPin.getPassword()).trim();

        if (card.isEmpty() || pin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Card Number and PIN.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pin.matches("\\d{4}")) {
            JOptionPane.showMessageDialog(this, "PIN must be exactly 4 digits.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Authenticate: card_number + PIN (SHA-256 compared in DB)
        String accountNumber = TransactionDAO.authenticateByCard(card, pin);

        if (accountNumber != null) {
            String name = TransactionDAO.getCustomerName(accountNumber);
            pfPin.setText("");

            // Always create a fresh Dashboard so balance/state is current
            mainFrame.mainPanel.add(new Dashboard(mainFrame, accountNumber, card, name), "Dashboard");
            mainFrame.cardLayout.show(mainFrame.mainPanel, "Dashboard");
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Card Number or PIN, or account is inactive.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            pfPin.setText("");
        }
    }
}
