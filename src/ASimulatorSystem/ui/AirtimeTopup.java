package ASimulatorSystem.ui;

import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.util.Validator;
import ASimulatorSystem.util.Formatter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class AirtimeTopup extends JPanel {

    private MainFrame mainFrame;
    private String accountNumber;

    private RoundedTextField tfPhone;
    private JLabel lblNetwork;
    private JComboBox<String> cbAmount;
    private RoundedButton btnTopup;

    private static final String[] AMOUNTS = {"10", "20", "50", "100", "200", "500", "1000"};

    public AirtimeTopup(MainFrame frame, String accountNumber) {
        this.mainFrame = frame;
        this.accountNumber = accountNumber;

        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        NavBar navBar = new NavBar(TransactionDAO.getCustomerName(accountNumber), accountNumber);
        navBar.logoutBtn.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(40, 100, 40, 100));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Airtime Top-Up", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(27, 79, 114));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        centerPanel.add(title, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        centerPanel.add(new JLabel("Phone Number:"), gbc);
        tfPhone = new RoundedTextField();
        tfPhone.setPreferredSize(new Dimension(250, 36));
        tfPhone.setToolTipText("07XX or 01XX format");
        gbc.gridx = 1;
        centerPanel.add(tfPhone, gbc);

        // Network auto-detect label
        lblNetwork = new JLabel(" ");
        lblNetwork.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        centerPanel.add(lblNetwork, gbc);

        tfPhone.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { detectNetwork(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { detectNetwork(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { detectNetwork(); }
        });

        gbc.gridy = 3; gbc.gridwidth = 1;
        centerPanel.add(new JLabel("Amount (KES):"), gbc);
        cbAmount = new JComboBox<>(AMOUNTS);
        gbc.gridx = 1;
        centerPanel.add(cbAmount, gbc);

        btnTopup = new RoundedButton("Buy Airtime");
        btnTopup.setFillColor(new Color(39, 174, 96));
        btnTopup.addActionListener(e -> processTopup());
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        centerPanel.add(btnTopup, gbc);

        add(centerPanel, BorderLayout.CENTER);

        RoundedButton btnBack = new RoundedButton("Back to Dashboard");
        btnBack.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Dashboard"));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(btnBack);
        add(south, BorderLayout.SOUTH);
    }

    private void detectNetwork() {
        String phone = tfPhone.getText();
        if (phone.matches("^07[368][0-9]{7}$")) {
            lblNetwork.setText("📶 Network: Airtel");
            lblNetwork.setForeground(new Color(231, 76, 60));
        } else if (phone.matches("^077[0-9]{7}$")) {
            lblNetwork.setText("📶 Network: Telkom");
            lblNetwork.setForeground(new Color(52, 152, 219));
        } else if (phone.matches("^(07[0-9]{8}|01[0-9]{8})$")) {
            lblNetwork.setText("📶 Network: Safaricom");
            lblNetwork.setForeground(new Color(39, 174, 96));
        } else {
            lblNetwork.setText(" ");
        }
    }

    private void processTopup() {
        String phone = tfPhone.getText();
        if (!Validator.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid phone number. Use 07XX or 01XX format.");
            return;
        }
        BigDecimal amount = new BigDecimal((String) cbAmount.getSelectedItem());
        BigDecimal balance = TransactionDAO.getBalance(accountNumber);
        if (balance.compareTo(amount) < 0) {
            JOptionPane.showMessageDialog(this, "Insufficient funds. Balance: KES " + Formatter.formatKES(balance));
            return;
        }
        boolean ok = TransactionDAO.logTransaction(accountNumber, false, amount, "Airtime Purchase", phone, BigDecimal.ZERO,
                "Airtime to " + phone + " [" + lblNetwork.getText().replace("📶 Network: ", "") + "]");
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "✅ " + Formatter.formatKES(amount) + " airtime sent to " + phone + " successfully!");
            tfPhone.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to purchase airtime.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
