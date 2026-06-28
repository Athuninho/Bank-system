package ASimulatorSystem.ui;

import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;
import ASimulatorSystem.util.FeeCalculator;
import ASimulatorSystem.util.Formatter;
import ASimulatorSystem.util.Validator;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MobileMoney extends JPanel {

    public MobileMoney(MainFrame frame, String accountNumber) {
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        NavBar navBar = new NavBar(TransactionDAO.getCustomerName(accountNumber), accountNumber);
        navBar.logoutBtn.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        content.add(buildWithdrawPanel(accountNumber, frame));
        content.add(buildReceivePanel(accountNumber));
        add(content, BorderLayout.CENTER);

        RoundedButton back = new RoundedButton("← Dashboard");
        back.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Dashboard"));
        JPanel south = new JPanel(); south.setOpaque(false); south.add(back);
        add(south, BorderLayout.SOUTH);
    }

    // ── Withdraw to M-Pesa ───────────────────────────────────────────
    private JPanel buildWithdrawPanel(String accountNumber, MainFrame frame) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createTitledBorder("📱 Withdraw to M-Pesa"));
        GridBagConstraints g = gbc();

        RoundedTextField tfPhone = field();  tfPhone.setToolTipText("07XX or 01XX");
        RoundedTextField tfAmt   = field();  tfAmt.setToolTipText("Min 100, Max 150,000");
        JLabel feeLabel = new JLabel("Fee: —"); feeLabel.setForeground(Color.GRAY);

        tfAmt.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                try {
                    BigDecimal amt = new BigDecimal(tfAmt.getText().trim());
                    BigDecimal fee = FeeCalculator.calculateMPesaFee(amt);
                    feeLabel.setText("Fee: " + Formatter.formatKES(fee) +
                        "  |  Total: " + Formatter.formatKES(amt.add(fee)));
                    feeLabel.setForeground(new Color(231, 76, 60));
                } catch (Exception ex) { feeLabel.setText("Fee: —"); feeLabel.setForeground(Color.GRAY); }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });

        g.gridy = 0; p.add(lbl("M-Pesa Number:"), g);
        g.gridy = 1; p.add(tfPhone, g);
        g.gridy = 2; p.add(lbl("Amount (KES):"), g);
        g.gridy = 3; p.add(tfAmt, g);
        g.gridy = 4; p.add(feeLabel, g);

        RoundedButton btn = new RoundedButton("Send to M-Pesa");
        btn.addActionListener(e -> {
            String phone = tfPhone.getText().trim();
            if (!Validator.isValidPhone(phone)) { showErr("Invalid phone number."); return; }
            BigDecimal amt;
            try { amt = new BigDecimal(tfAmt.getText().trim()); }
            catch (Exception ex) { showErr("Invalid amount."); return; }
            if (amt.compareTo(new BigDecimal("100")) < 0 || amt.compareTo(new BigDecimal("150000")) > 0) {
                showErr("Amount must be between KES 100 and KES 150,000."); return;
            }
            BigDecimal fee   = FeeCalculator.calculateMPesaFee(amt);
            BigDecimal total = amt.add(fee);
            BigDecimal bal   = TransactionDAO.getBalance(accountNumber);
            if (bal.compareTo(total) < 0) {
                showErr("Insufficient funds.\nNeed " + Formatter.formatKES(total) +
                        " (incl. fee " + Formatter.formatKES(fee) + ").\nBalance: " + Formatter.formatKES(bal));
                return;
            }
            // Simulate STK push with a 2-second spinner
            JDialog dlg = new JDialog(frame, "Processing", true);
            dlg.setSize(250, 100);
            dlg.setLocationRelativeTo(frame);
            dlg.add(new JLabel("⏳ Awaiting STK Push confirmation…", SwingConstants.CENTER));
            Timer timer = new Timer(2000, ev -> {
                dlg.dispose();
                boolean ok = TransactionDAO.logTransaction(accountNumber, false, amt,
                    "M-Pesa Withdrawal", phone, fee, "M-Pesa to " + phone);
                if (ok) {
                    JOptionPane.showMessageDialog(this,
                        "✅ KES " + Formatter.formatKES(amt) + " sent to " + phone +
                        "\nFee charged: " + Formatter.formatKES(fee));
                    tfPhone.setText(""); tfAmt.setText("");
                } else {
                    showErr("Transaction failed — insufficient funds.");
                }
            });
            timer.setRepeats(false); timer.start(); dlg.setVisible(true);
        });
        g.gridy = 5; p.add(btn, g);
        return p;
    }

    // ── Receive via Paybill ──────────────────────────────────────────
    private JPanel buildReceivePanel(String accountNumber) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createTitledBorder("📩 Receive via Paybill"));
        GridBagConstraints g = gbc();

        JLabel info = new JLabel("<html>" +
            "<b>Paybill Number:</b> 247247<br><br>" +
            "<b>Account Number:</b> " + accountNumber + "<br><br>" +
            "<i>Share these details to receive M-Pesa payments.</i></html>");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridy = 0; p.add(info, g);

        RoundedButton sim = new RoundedButton("Simulate Incoming Deposit");
        sim.setFillColor(new Color(39, 174, 96));
        sim.addActionListener(e -> {
            BigDecimal amt = BigDecimal.valueOf(500 + Math.random() * 9500).setScale(2, RoundingMode.HALF_UP);
            TransactionDAO.logTransaction(accountNumber, true, amt,
                "M-Pesa Deposit", "PAYBILL-247247", BigDecimal.ZERO,
                "M-Pesa Paybill Deposit 247247");
            JOptionPane.showMessageDialog(this,
                "✅ Simulated M-Pesa deposit of " + Formatter.formatKES(amt) + " received!");
        });
        g.gridy = 1; p.add(sim, g);
        return p;
    }

    private RoundedTextField field() { RoundedTextField tf = new RoundedTextField(); tf.setPreferredSize(new Dimension(240, 36)); return tf; }
    private JLabel lbl(String t) { JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); return l; }
    private GridBagConstraints gbc() { GridBagConstraints g = new GridBagConstraints(); g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(8, 12, 8, 12); return g; }
    private void showErr(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
}
