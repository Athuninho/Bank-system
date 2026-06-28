package ASimulatorSystem.ui;

import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.util.Formatter;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JPanel {

    private final MainFrame mainFrame;
    private final String accountNumber;
    private final String cardNumber;
    private final String customerName;

    public Dashboard(MainFrame frame, String accountNumber, String cardNumber, String customerName) {
        this.mainFrame     = frame;
        this.accountNumber = accountNumber;
        this.cardNumber    = cardNumber;
        this.customerName  = customerName;

        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        // Top nav bar
        NavBar navBar = new NavBar(customerName, cardNumber);
        navBar.logoutBtn.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        // Live balance strip
        JPanel balanceBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 6));
        balanceBar.setBackground(new Color(230, 240, 255));
        JLabel balLbl = new JLabel("Available Balance: " +
            Formatter.formatKES(TransactionDAO.getBalance(accountNumber)));
        balLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        balLbl.setForeground(new Color(27, 79, 114));
        balanceBar.add(balLbl);
        add(balanceBar, BorderLayout.BEFORE_FIRST_LINE);

        // North composite
        JPanel northComposite = new JPanel(new BorderLayout());
        northComposite.setOpaque(false);
        northComposite.add(navBar, BorderLayout.NORTH);
        northComposite.add(balanceBar, BorderLayout.SOUTH);
        remove(navBar);
        remove(balanceBar);
        add(northComposite, BorderLayout.NORTH);

        // Greeting
        JLabel greeting = new JLabel("Hello, " + customerName + "! What would you like to do today?",
                SwingConstants.CENTER);
        greeting.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        greeting.setForeground(new Color(100, 100, 130));
        greeting.setBorder(BorderFactory.createEmptyBorder(16, 0, 4, 0));

        // Menu grid (3 × 3)
        JPanel grid = new JPanel(new GridLayout(3, 3, 16, 16));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(12, 50, 20, 50));

        Object[][] menus = {
            {"💰",  "Deposit",          "Transactions"},
            {"💸",  "Cash Withdrawal",  "Transactions"},
            {"⚡",  "Fast Cash",        "Transactions"},
            {"📊",  "Balance Enquiry",  "Transactions"},
            {"📋",  "Mini Statement",   "MiniStatement"},
            {"📱",  "Mobile Money",     "MobileMoney"},
            {"🔄",  "Transfers",        "Transfers"},
            {"📡",  "Airtime Top-Up",   "AirtimeTopup"},
            {"🏛",  "Govt Payments",    "GovtPayments"},
        };

        for (Object[] m : menus) {
            RoundedButton btn = new RoundedButton(
                "<html><center>" + m[0] + "<br><span style='font-size:10px'>" + m[1] + "</span></center></html>");
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.addActionListener(e -> navigate((String) m[2]));
            grid.add(btn);
        }

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(greeting, BorderLayout.NORTH);
        center.add(grid, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Muheza Bank · Secure Banking · © 2026", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));
        add(footer, BorderLayout.SOUTH);
    }

    private void navigate(String screen) {
        JPanel panel = switch (screen) {
            case "Transactions"  -> new Transactions(mainFrame, accountNumber);
            case "MiniStatement" -> new MiniStatement(mainFrame, accountNumber);
            case "MobileMoney"   -> new MobileMoney(mainFrame, accountNumber);
            case "Transfers"     -> new Transfers(mainFrame, accountNumber);
            case "AirtimeTopup"  -> new AirtimeTopup(mainFrame, accountNumber);
            case "GovtPayments"  -> new GovernmentPayments(mainFrame, accountNumber);
            default              -> null;
        };
        if (panel != null) {
            mainFrame.mainPanel.add(panel, screen);
            mainFrame.cardLayout.show(mainFrame.mainPanel, screen);
        }
    }
}
