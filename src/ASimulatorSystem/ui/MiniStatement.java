package ASimulatorSystem.ui;

import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.NavBar;
import ASimulatorSystem.db.Conn;
import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.util.Formatter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MiniStatement extends JPanel {

    private MainFrame mainFrame;
    private String accountNumber;

    private static final Color CREDIT_COLOR = new Color(39, 174, 96);
    private static final Color DEBIT_COLOR  = new Color(231, 76, 60);

    public MiniStatement(MainFrame frame, String accountNumber) {
        this.mainFrame = frame;
        this.accountNumber = accountNumber;

        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        NavBar navBar = new NavBar(TransactionDAO.getCustomerName(accountNumber), accountNumber);
        navBar.logoutBtn.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Login"));
        add(navBar, BorderLayout.NORTH);

        JLabel title = new JLabel("Mini Statement — Last 10 Transactions", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(27, 79, 114));
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        
        // Let's bundle title and table in center
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(title, BorderLayout.NORTH);

        // Build table
        String[] columns = {"Date", "Description", "Debit (KES)", "Credit (KES)", "Balance (KES)"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(27, 79, 114));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(224, 224, 224));
        table.setSelectionBackground(new Color(210, 230, 255));

        // Custom renderer for color-coding credits/debits
        DefaultTableCellRenderer colorRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                String cell = value != null ? value.toString() : "";
                if (column == 2 && !cell.isEmpty()) {           // Debit column
                    c.setForeground(DEBIT_COLOR);
                } else if (column == 3 && !cell.isEmpty()) {    // Credit column
                    c.setForeground(CREDIT_COLOR);
                } else {
                    c.setForeground(Color.DARK_GRAY);
                }
                setHorizontalAlignment(column >= 2 ? RIGHT : LEFT);
                return c;
            }
        };
        for (int i = 0; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(colorRenderer);
        }

        loadTransactions(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(10, 20, 10, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        RoundedButton btnBack = new RoundedButton("Back to Dashboard");
        btnBack.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Dashboard"));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(btnBack);
        add(south, BorderLayout.SOUTH);
    }

    private boolean isCreditType(String type) {
        return "Deposit".equals(type) || "M-Pesa Deposit".equals(type);
    }

    private void loadTransactions(DefaultTableModel model) {
        Conn conn = new Conn();
        BigDecimal runningBalance = BigDecimal.ZERO;

        try {
            // Fetch all transactions in chronological order to compute correct running balance
            PreparedStatement allPst = conn.c.prepareStatement(
                "SELECT transaction_type, amount, transaction_fee FROM transactions WHERE account_number = ? ORDER BY transaction_date ASC"
            );
            allPst.setString(1, accountNumber);
            ResultSet allRs = allPst.executeQuery();
            
            java.util.List<Object[]> allRows = new java.util.ArrayList<>();
            while (allRs.next()) {
                allRows.add(new Object[]{
                    allRs.getString("transaction_type"),
                    allRs.getBigDecimal("amount"),
                    allRs.getBigDecimal("transaction_fee")
                });
            }

            // Compute running balance up to start index of last 10
            int startIdx = Math.max(0, allRows.size() - 10);
            for (int i = 0; i < startIdx; i++) {
                String type = (String) allRows.get(i)[0];
                BigDecimal amt = (BigDecimal) allRows.get(i)[1];
                BigDecimal fee = (BigDecimal) allRows.get(i)[2];
                if (isCreditType(type)) {
                    runningBalance = runningBalance.add(amt);
                } else {
                    runningBalance = runningBalance.subtract(amt.add(fee));
                }
            }

            // Fetch last 10 details to populate table
            PreparedStatement pst = conn.c.prepareStatement(
                "SELECT transaction_date, transaction_type, amount, recipient_account, narration, transaction_fee " +
                "FROM transactions WHERE account_number = ? ORDER BY transaction_date ASC LIMIT 10 OFFSET ?"
            );
            pst.setString(1, accountNumber);
            pst.setInt(2, startIdx);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String date = rs.getString("transaction_date");
                String txType = rs.getString("transaction_type");
                BigDecimal amt = rs.getBigDecimal("amount");
                BigDecimal fee = rs.getBigDecimal("transaction_fee");
                String recipient = rs.getString("recipient_account");
                String narration = rs.getString("narration");

                String description = narration != null && !narration.isEmpty() ? narration : txType;
                if (recipient != null && !recipient.isEmpty()) {
                    description += " (" + recipient + ")";
                }

                String debit = "";
                String credit = "";
                if (isCreditType(txType)) {
                    runningBalance = runningBalance.add(amt);
                    credit = Formatter.formatKES(amt);
                } else {
                    runningBalance = runningBalance.subtract(amt.add(fee));
                    debit = Formatter.formatKES(amt.add(fee)); // include fee in debits
                }

                model.addRow(new Object[]{
                    date, description, debit, credit, Formatter.formatKES(runningBalance)
                });
            }

            if (model.getRowCount() == 0) {
                model.addRow(new Object[]{"—", "No transactions found", "", "", ""});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            model.addRow(new Object[]{"Error", ex.getMessage(), "", "", ""});
        }
    }
}
