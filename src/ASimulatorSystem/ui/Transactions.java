package ASimulatorSystem.ui;

import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;
import ASimulatorSystem.util.Formatter;
import ASimulatorSystem.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class Transactions extends JPanel {

    private static final BigDecimal[] FAST_CASH_AMOUNTS = {
        new BigDecimal("500"),  new BigDecimal("1000"),  new BigDecimal("2000"),
        new BigDecimal("5000"), new BigDecimal("10000"), new BigDecimal("20000")
    };

    public Transactions(MainFrame frame, String accountNumber) {
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        NavBar navBar = new NavBar(TransactionDAO.getCustomerName(accountNumber), accountNumber);
        navBar.logoutBtn.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("💰 Deposit",       depositTab(accountNumber));
        tabs.addTab("💸 Withdraw",      withdrawTab(accountNumber));
        tabs.addTab("⚡ Fast Cash",     fastCashTab(accountNumber));
        tabs.addTab("📊 Balance",       balanceTab(accountNumber));
        add(tabs, BorderLayout.CENTER);

        RoundedButton back = new RoundedButton("← Dashboard");
        back.addActionListener(e -> frame.cardLayout.show(frame.mainPanel, "Dashboard"));
        JPanel south = new JPanel(); south.setOpaque(false);
        south.add(back);
        add(south, BorderLayout.SOUTH);
    }

    // ── Deposit ──────────────────────────────────────────────────────
    private JPanel depositTab(String acc) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0; p.add(boldLabel("Amount to Deposit (KES)"), g);
        RoundedTextField tf = field();
        g.gridy = 1; p.add(tf, g);
        RoundedButton btn = new RoundedButton("Deposit");
        btn.setFillColor(new Color(39, 174, 96));
        btn.addActionListener(e -> {
            BigDecimal amt = parseAmount(tf.getText());
            if (amt == null) return;
            if (TransactionDAO.logTransaction(acc, true, amt, "Deposit", null, BigDecimal.ZERO, "Cash Deposit")) {
                msg("✅ " + Formatter.formatKES(amt) + " deposited successfully.");
                tf.setText("");
            } else showErr("Deposit failed.");
        });
        g.gridy = 2; p.add(btn, g);
        return p;
    }

    // ── Withdrawal ───────────────────────────────────────────────────
    private JPanel withdrawTab(String acc) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = gbc();

        g.gridy = 0; p.add(boldLabel("Amount to Withdraw (KES)"), g);
        RoundedTextField tf = field();
        g.gridy = 1; p.add(tf, g);
        RoundedButton btn = new RoundedButton("Withdraw");
        btn.addActionListener(e -> {
            BigDecimal amt = parseAmount(tf.getText());
            if (amt == null) return;
            BigDecimal bal = TransactionDAO.getBalance(acc);
            if (bal.compareTo(amt) < 0) { showErr("Insufficient funds. Balance: " + Formatter.formatKES(bal)); return; }
            if (TransactionDAO.logTransaction(acc, false, amt, "Withdrawal", null, BigDecimal.ZERO, "Cash Withdrawal")) {
                msg("✅ " + Formatter.formatKES(amt) + " withdrawn.");
                tf.setText("");
            } else showErr("Withdrawal failed.");
        });
        g.gridy = 2; p.add(btn, g);
        return p;
    }

    // ── Fast Cash ────────────────────────────────────────────────────
    private JPanel fastCashTab(String acc) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lbl = new JLabel("Select Amount", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setBorder(new EmptyBorder(20, 0, 10, 0));
        p.add(lbl, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(10, 60, 20, 60));
        for (BigDecimal amt : FAST_CASH_AMOUNTS) {
            RoundedButton btn = new RoundedButton(Formatter.formatKES(amt));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.addActionListener(e -> {
                BigDecimal bal = TransactionDAO.getBalance(acc);
                if (bal.compareTo(amt) < 0) { showErr("Insufficient funds. Balance: " + Formatter.formatKES(bal)); return; }
                if (TransactionDAO.logTransaction(acc, false, amt, "Fast Cash", null, BigDecimal.ZERO, "Fast Cash Withdrawal")) {
                    msg("✅ " + Formatter.formatKES(amt) + " dispensed.");
                } else showErr("Transaction failed.");
            });
            grid.add(btn);
        }
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    // ── Balance ──────────────────────────────────────────────────────
    private JPanel balanceTab(String acc) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        BigDecimal bal = TransactionDAO.getBalance(acc);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(10, 20, 10, 20);

        JLabel t = new JLabel("Account Balance", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridy = 0; p.add(t, g);

        JLabel v = new JLabel(Formatter.formatKES(bal), SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 44));
        v.setForeground(new Color(27, 79, 114));
        g.gridy = 1; p.add(v, g);

        JLabel note = new JLabel("Available Balance · Account: " + acc, SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(Color.GRAY);
        g.gridy = 2; p.add(note, g);
        return p;
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }
    private RoundedTextField field() {
        RoundedTextField tf = new RoundedTextField();
        tf.setPreferredSize(new Dimension(260, 38));
        return tf;
    }
    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 20, 10, 20);
        return g;
    }
    private BigDecimal parseAmount(String s) {
        if (!Validator.isValidAmount(s)) { showErr("Invalid amount."); return null; }
        return new BigDecimal(s.replace(",", ""));
    }
    private void msg(String m) { JOptionPane.showMessageDialog(this, m); }
    private void showErr(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
}
