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

public class Transfers extends JPanel {

    public Transfers(MainFrame frame, String accountNumber) {
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        NavBar navBar = new NavBar(TransactionDAO.getCustomerName(accountNumber), accountNumber);
        navBar.logoutBtn.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 16, 10, 16);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;

        JLabel title = new JLabel("Transfer Funds", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(27, 79, 114));
        g.gridy = 0; g.gridwidth = 2; center.add(title, g);

        // Transfer type selector
        g.gridy = 1; g.gridwidth = 1; center.add(lbl("Transfer Type:"), g);
        String[] types = {"Within Muheza Bank", "PesaLink (Other Banks)"};
        JComboBox<String> cbType = new JComboBox<>(types);
        g.gridx = 1; center.add(cbType, g);

        // Recipient bank (PesaLink only)
        g.gridx = 0; g.gridy = 2; center.add(lbl("Recipient Bank:"), g);
        String[] banks = {"—","Equity","KCB","Co-op","Absa","NCBA","DTB","Family Bank","I&M"};
        JComboBox<String> cbBank = new JComboBox<>(banks);
        cbBank.setEnabled(false);
        g.gridx = 1; center.add(cbBank, g);

        cbType.addActionListener(e -> cbBank.setEnabled("PesaLink (Other Banks)".equals(cbType.getSelectedItem())));

        g.gridx = 0; g.gridy = 3; center.add(lbl("Recipient Account Number:"), g);
        RoundedTextField tfRecipient = field();
        g.gridx = 1; center.add(tfRecipient, g);

        g.gridx = 0; g.gridy = 4; center.add(lbl("Amount (KES):"), g);
        RoundedTextField tfAmount = field();
        g.gridx = 1; center.add(tfAmount, g);

        g.gridx = 0; g.gridy = 5; center.add(lbl("Narration (optional):"), g);
        RoundedTextField tfNarration = field();
        g.gridx = 1; center.add(tfNarration, g);

        // Live fee display
        JLabel feeLabel = new JLabel("Fee: —");
        feeLabel.setForeground(Color.GRAY);
        tfAmount.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                try {
                    BigDecimal amt = new BigDecimal(tfAmount.getText().trim());
                    BigDecimal fee = "PesaLink (Other Banks)".equals(cbType.getSelectedItem())
                        ? FeeCalculator.calculatePesaLinkFee(amt) : BigDecimal.ZERO;
                    feeLabel.setText(fee.compareTo(BigDecimal.ZERO) > 0
                        ? "PesaLink Fee: " + Formatter.formatKES(fee) + "  |  Total: " + Formatter.formatKES(amt.add(fee))
                        : "No fee (internal transfer)");
                    feeLabel.setForeground(fee.compareTo(BigDecimal.ZERO) > 0 ? new Color(231, 76, 60) : Color.GRAY);
                } catch (Exception ex) { feeLabel.setText("Fee: —"); feeLabel.setForeground(Color.GRAY); }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2; center.add(feeLabel, g);

        RoundedButton btnProceed = new RoundedButton("Proceed →");
        g.gridy = 7; center.add(btnProceed, g);

        add(center, BorderLayout.CENTER);

        RoundedButton back = new RoundedButton("← Dashboard");
        back.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Dashboard"));
        JPanel south = new JPanel(); south.setOpaque(false); south.add(back);
        add(south, BorderLayout.SOUTH);

        // ── Action ──────────────────────────────────────────────────
        btnProceed.addActionListener(e -> {
            String type      = (String) cbType.getSelectedItem();
            String bank      = (String) cbBank.getSelectedItem();
            String recipient = tfRecipient.getText().trim();
            String amtStr    = tfAmount.getText().trim();
            String narration = tfNarration.getText().trim();
            boolean isPesa   = "PesaLink (Other Banks)".equals(type);

            if (recipient.isEmpty() || amtStr.isEmpty()) { showErr("Fill all required fields."); return; }
            if (!Validator.isValidAmount(amtStr)) { showErr("Invalid amount."); return; }
            if (isPesa && "—".equals(bank)) { showErr("Please select a recipient bank."); return; }

            BigDecimal amt = new BigDecimal(amtStr);
            if (amt.compareTo(new BigDecimal("999999")) > 0) {
                showErr("Amount exceeds PesaLink limit of KES 999,999."); return; }

            BigDecimal fee   = isPesa ? FeeCalculator.calculatePesaLinkFee(amt) : BigDecimal.ZERO;
            BigDecimal total = amt.add(fee);
            BigDecimal bal   = TransactionDAO.getBalance(accountNumber);

            if (bal.compareTo(total) < 0) {
                showErr("Insufficient funds.\nNeed: " + Formatter.formatKES(total) +
                        "\nBalance: " + Formatter.formatKES(bal)); return;
            }

            // Step 1 — Summary confirmation
            String summary =
                "Transfer Type:  " + type + "\n" +
                (isPesa ? "Bank:           " + bank + "\n" : "") +
                "To Account:     " + recipient + "\n" +
                "Amount:         " + Formatter.formatKES(amt) + "\n" +
                (fee.compareTo(BigDecimal.ZERO) > 0 ? "Fee:            " + Formatter.formatKES(fee) + "\n" : "") +
                "Total Debited:  " + Formatter.formatKES(total) + "\n\n" +
                "Do you confirm this transfer?";

            if (JOptionPane.showConfirmDialog(this, summary, "Confirm Transfer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

            // Step 2 — PIN verification
            JPasswordField pf = new JPasswordField();
            if (JOptionPane.showConfirmDialog(this, pf, "Enter your ATM PIN to authorise:", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

            String enteredPin = new String(pf.getPassword());
            if (!TransactionDAO.verifyPin(accountNumber, enteredPin)) {
                showErr("Incorrect PIN. Transfer cancelled."); return;
            }

            String txType = isPesa ? "PesaLink Transfer" : "Internal Transfer";
            boolean ok = TransactionDAO.logTransaction(accountNumber, false, amt, txType, recipient, fee,
                narration.isEmpty() ? txType + " to " + recipient : narration);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                    "✅ Transfer of " + Formatter.formatKES(amt) + " to " + recipient + " successful!");
                tfRecipient.setText(""); tfAmount.setText(""); tfNarration.setText("");
            } else showErr("Transfer failed.");
        });
    }

    private RoundedTextField field() { RoundedTextField tf = new RoundedTextField(); tf.setPreferredSize(new Dimension(240, 36)); return tf; }
    private JLabel lbl(String t) { JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); return l; }
    private void showErr(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
}
