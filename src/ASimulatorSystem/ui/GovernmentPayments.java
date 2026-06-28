package ASimulatorSystem.ui;

import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.util.Formatter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class GovernmentPayments extends JPanel {

    private MainFrame mainFrame;
    private String accountNumber;

    private JComboBox<String> cbPaymentType;
    private RoundedTextField tfMemberNo;
    private JLabel lblAmountInfo;
    private RoundedTextField tfAmount;
    private RoundedButton btnPay;

    public GovernmentPayments(MainFrame frame, String accountNumber) {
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

        JLabel title = new JLabel("Government Payments", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(27, 79, 114));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        centerPanel.add(title, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        centerPanel.add(new JLabel("Payment Type:"), gbc);
        cbPaymentType = new JComboBox<>(new String[]{"NHIF", "NSSF"});
        gbc.gridx = 1;
        centerPanel.add(cbPaymentType, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        centerPanel.add(new JLabel("Member / ID Number:"), gbc);
        tfMemberNo = new RoundedTextField();
        tfMemberNo.setPreferredSize(new Dimension(250, 36));
        gbc.gridx = 1;
        centerPanel.add(tfMemberNo, gbc);

        // Dynamic amount info panel
        lblAmountInfo = new JLabel("NHIF Contribution: KES 500 (Self-Employed)");
        lblAmountInfo.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblAmountInfo.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        centerPanel.add(lblAmountInfo, gbc);

        gbc.gridy = 4; gbc.gridwidth = 1;
        centerPanel.add(new JLabel("Amount (KES):"), gbc);
        tfAmount = new RoundedTextField();
        tfAmount.setPreferredSize(new Dimension(250, 36));
        tfAmount.setText("500");
        gbc.gridx = 1;
        centerPanel.add(tfAmount, gbc);

        // Update hint when payment type changes
        cbPaymentType.addActionListener(e -> {
            if ("NHIF".equals(cbPaymentType.getSelectedItem())) {
                lblAmountInfo.setText("NHIF Contribution: KES 500 (Self-Employed)");
                tfAmount.setText("500");
            } else {
                lblAmountInfo.setText("NSSF Contribution: KES 200 minimum or 6% of salary");
                tfAmount.setText("200");
            }
        });

        btnPay = new RoundedButton("Make Payment");
        btnPay.setFillColor(new Color(27, 79, 114));
        btnPay.addActionListener(e -> processPayment());
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        centerPanel.add(btnPay, gbc);

        add(centerPanel, BorderLayout.CENTER);

        RoundedButton btnBack = new RoundedButton("Back to Dashboard");
        btnBack.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Dashboard"));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(btnBack);
        add(south, BorderLayout.SOUTH);
    }

    private void processPayment() {
        String memberNo = tfMemberNo.getText().trim();
        String amountStr = tfAmount.getText().trim();
        String payType = (String) cbPaymentType.getSelectedItem();

        if (memberNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Member / ID Number.");
            return;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount.");
            return;
        }
        BigDecimal minAmount = "NHIF".equals(payType) ? new BigDecimal("500") : new BigDecimal("200");
        if (amount.compareTo(minAmount) < 0) {
            JOptionPane.showMessageDialog(this, "Minimum " + payType + " contribution is KES " + Formatter.formatKES(minAmount));
            return;
        }
        BigDecimal balance = TransactionDAO.getBalance(accountNumber);
        if (balance.compareTo(amount) < 0) {
            JOptionPane.showMessageDialog(this, "Insufficient funds. Balance: " + Formatter.formatKES(balance));
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Pay " + Formatter.formatKES(amount) + " to " + payType + " (Member: " + memberNo + ")?",
                "Confirm Payment", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = TransactionDAO.logTransaction(accountNumber, false, amount, "Government Payment", memberNo,
                    BigDecimal.ZERO, payType + " Payment — Member: " + memberNo);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "✅ " + Formatter.formatKES(amount) + " paid to " + payType + " successfully!\nMember No: " + memberNo);
                tfMemberNo.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
