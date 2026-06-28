package ASimulatorSystem.ui;

import ASimulatorSystem.db.Conn;
import ASimulatorSystem.db.TransactionDAO;
import ASimulatorSystem.ui.components.RoundedButton;
import ASimulatorSystem.ui.components.RoundedTextField;
import ASimulatorSystem.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;

public class Signup extends JPanel {

    private final MainFrame mainFrame;
    private JPanel steps;
    private CardLayout stepLayout;

    // ── Step 1: Personal ────────────────────────────────────────────
    private RoundedTextField tfFirst, tfMiddle, tfLast, tfDob, tfEmail, tfPhone;
    private JComboBox<String> cbGender, cbMarital;

    // ── Step 2: KYC / Employment ────────────────────────────────────
    private RoundedTextField tfNationalId, tfKraPin, tfOccupation, tfEmployer, tfIncome;
    private JComboBox<String> cbIdType, cbSourceOfFunds, cbCounty, cbTown;

    // ── Step 3: Account ─────────────────────────────────────────────
    private JComboBox<String> cbAccountType;
    private RoundedTextField tfPin, tfPinConfirm;
    private JCheckBox chkOnlineBanking, chkSmsAlerts, chkAtmCard;

    private static final String[] COUNTIES = {
        "Mombasa","Kwale","Kilifi","Tana River","Lamu","Taita-Taveta",
        "Garissa","Wajir","Mandera","Marsabit","Isiolo","Meru",
        "Tharaka-Nithi","Embu","Kitui","Machakos","Makueni","Nyandarua",
        "Nyeri","Kirinyaga","Murang'a","Kiambu","Turkana","West Pokot",
        "Samburu","Trans Nzoia","Uasin Gishu","Elgeyo-Marakwet","Nandi",
        "Baringo","Laikipia","Nakuru","Narok","Kajiado","Kericho",
        "Bomet","Kakamega","Vihiga","Bungoma","Busia","Siaya",
        "Kisumu","Homa Bay","Migori","Kisii","Nyamira","Nairobi"
    };

    public Signup(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 249));

        // Header
        JLabel header = new JLabel("Open an Account — Muheza Bank", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(27, 79, 114));
        header.setBorder(new EmptyBorder(18, 0, 6, 0));
        add(header, BorderLayout.NORTH);

        // Step indicator strip
        JPanel stepBar = buildStepBar();
        add(stepBar, BorderLayout.BEFORE_FIRST_LINE);   // under header via BorderLayout trick
        // Use a combined north panel
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(stepBar, BorderLayout.SOUTH);
        remove(header);
        add(north, BorderLayout.NORTH);

        stepLayout = new CardLayout();
        steps = new JPanel(stepLayout);
        steps.setOpaque(false);
        steps.add(buildStep1(), "Step1");
        steps.add(buildStep2(), "Step2");
        steps.add(buildStep3(), "Step3");
        add(new JScrollPane(steps), BorderLayout.CENTER);

        JButton backLink = new JButton("← Back to Login");
        backLink.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backLink.setBorderPainted(false);
        backLink.setContentAreaFilled(false);
        backLink.setForeground(new Color(27, 79, 114));
        backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLink.addActionListener(e -> mainFrame.cardLayout.show(mainFrame.mainPanel, "Login"));
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.setOpaque(false);
        south.add(backLink);
        add(south, BorderLayout.SOUTH);
    }

    // ----------------------------------------------------------------
    private JPanel buildStepBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 8));
        bar.setBackground(new Color(230, 237, 245));
        String[] labels = {"1 · Personal Info", "2 · KYC & Employment", "3 · Account Setup"};
        for (String l : labels) {
            JLabel lbl = new JLabel(l);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(new Color(80, 100, 130));
            bar.add(lbl);
        }
        return bar;
    }

    // ================================================================
    // STEP 1 — Personal Information
    // ================================================================
    private JPanel buildStep1() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(24, 60, 24, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        sectionTitle(panel, g, 0, "Personal Information");

        tfFirst  = roundField(); tfMiddle = roundField(); tfLast = roundField();
        tfDob    = roundField(); tfPhone  = roundField(); tfEmail = roundField();

        tfDob.setToolTipText("Format: YYYY-MM-DD");
        tfPhone.setToolTipText("07XX or 01XX format");

        cbGender  = new JComboBox<>(new String[]{"Male","Female","Other"});
        cbMarital = new JComboBox<>(new String[]{"Single","Married","Divorced","Widowed"});

        addRow(panel, g, 1, "First Name *",  tfFirst,  "Middle Name",  tfMiddle);
        addRow(panel, g, 2, "Last Name *",   tfLast,   "Date of Birth * (YYYY-MM-DD)", tfDob);
        addRow(panel, g, 3, "Phone Number *",tfPhone,  "Email Address",  tfEmail);
        addRow(panel, g, 4, "Gender",        cbGender, "Marital Status", cbMarital);

        navButtons(panel, g, 5, null, "Next →", () -> {}, () -> {
            if (tfFirst.getText().isBlank() || tfLast.getText().isBlank()
                    || tfDob.getText().isBlank() || tfPhone.getText().isBlank()) {
                showErr("Please fill all required (*) fields.");
                return;
            }
            if (!Validator.isValidPhone(tfPhone.getText().trim())) {
                showErr("Invalid phone number. Use 07XX or 01XX format.");
                return;
            }
            stepLayout.show(steps, "Step2");
        });
        return panel;
    }

    // ================================================================
    // STEP 2 — KYC & Employment
    // ================================================================
    private JPanel buildStep2() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(24, 60, 24, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        sectionTitle(panel, g, 0, "Identity & Compliance (KYC)");

        tfNationalId = roundField(); tfKraPin = roundField();
        cbIdType     = new JComboBox<>(new String[]{"National ID","Passport","Military ID","Alien Card"});
        cbSourceOfFunds = new JComboBox<>(new String[]{"Employment","Business","Investments","Other"});
        cbCounty = new JComboBox<>(COUNTIES);
        cbTown = new JComboBox<>(new String[]{"Nairobi","Mombasa","Kisumu","Nakuru","Eldoret","Thika","Other"});

        tfNationalId.setToolTipText("National ID: 7–8 digits  |  Passport: starts with letter");
        tfKraPin.setToolTipText("Format: A000000000B");

        addRow(panel, g, 1, "ID Type *",     cbIdType,     "ID Number *",       tfNationalId);
        addRow(panel, g, 2, "KRA PIN *",     tfKraPin,     "Source of Funds *", cbSourceOfFunds);

        sectionTitle(panel, g, 3, "Contact & Employment");
        tfOccupation = roundField(); tfEmployer = roundField(); tfIncome = roundField();

        addRow(panel, g, 4, "County",        cbCounty,     "Town / City",       cbTown);
        addRow(panel, g, 5, "Occupation",    tfOccupation, "Employer / Business",tfEmployer);

        g.gridx = 0; g.gridy = 6; g.gridwidth = 1;
        panel.add(label("Est. Monthly Income (KES)"), g);
        g.gridx = 1; panel.add(tfIncome, g);
        g.gridwidth = 2;

        // WHT note
        g.gridx = 0; g.gridy = 7; g.gridwidth = 4;
        JTextArea note = new JTextArea(
            "ℹ Interest on your account is subject to 15% Withholding Tax (WHT) as per KRA regulations.");
        note.setWrapStyleWord(true); note.setLineWrap(true);
        note.setEditable(false); note.setOpaque(false);
        note.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        note.setForeground(new Color(100, 100, 130));
        panel.add(note, g);

        navButtons(panel, g, 8,
            () -> stepLayout.show(steps, "Step1"),
            "Next →",
            () -> stepLayout.show(steps, "Step1"),
            () -> {
                String id  = tfNationalId.getText().trim();
                String kra = tfKraPin.getText().trim().toUpperCase();
                String typ = (String) cbIdType.getSelectedItem();
                if (id.isEmpty() || kra.isEmpty()) { showErr("ID Number and KRA PIN are required."); return; }
                if (!Validator.isValidKRAPin(kra)) { showErr("Invalid KRA PIN. Expected format: A000000000B"); return; }
                boolean idOk = "National ID".equals(typ) ? Validator.isValidNationalID(id)
                             : "Passport".equals(typ)    ? Validator.isValidPassport(id)
                             : !id.isEmpty();
                if (!idOk) { showErr("Invalid ID Number for type: " + typ); return; }
                stepLayout.show(steps, "Step3");
            });
        return panel;
    }

    // ================================================================
    // STEP 3 — Account Setup
    // ================================================================
    private JPanel buildStep3() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(24, 60, 24, 60));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        sectionTitle(panel, g, 0, "Account Type & Security");

        cbAccountType = new JComboBox<>(new String[]{
            "Savings","Current","Student","Business","Fixed Deposit"});
        tfPin        = roundField(); tfPin.setToolTipText("4 digits");
        tfPinConfirm = roundField(); tfPinConfirm.setToolTipText("Repeat PIN");

        // Mask PIN fields
        JPasswordField pinF = new JPasswordField(); pinF.setPreferredSize(new Dimension(220, 36));
        JPasswordField pinC = new JPasswordField(); pinC.setPreferredSize(new Dimension(220, 36));

        g.gridx = 0; g.gridy = 1; g.gridwidth = 1;
        panel.add(label("Account Type *"), g);
        g.gridx = 1; panel.add(cbAccountType, g);

        g.gridx = 0; g.gridy = 2; panel.add(label("Choose PIN * (4 digits)"), g);
        g.gridx = 1; panel.add(pinF, g);

        g.gridx = 0; g.gridy = 3; panel.add(label("Confirm PIN *"), g);
        g.gridx = 1; panel.add(pinC, g);

        sectionTitle(panel, g, 4, "Optional Services");
        chkOnlineBanking = new JCheckBox("Internet / Mobile Banking");
        chkSmsAlerts     = new JCheckBox("SMS Alerts");
        chkAtmCard       = new JCheckBox("ATM / Debit Card");
        chkOnlineBanking.setOpaque(false);
        chkSmsAlerts.setOpaque(false);
        chkAtmCard.setOpaque(false);

        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; panel.add(chkOnlineBanking, g);
        g.gridy = 6; panel.add(chkSmsAlerts, g);
        g.gridy = 7; panel.add(chkAtmCard, g);

        navButtons(panel, g, 8,
            () -> stepLayout.show(steps, "Step2"),
            "Create Account ✓",
            () -> stepLayout.show(steps, "Step2"),
            () -> {
                String p1 = new String(pinF.getPassword());
                String p2 = new String(pinC.getPassword());
                if (!p1.matches("\\d{4}")) { showErr("PIN must be exactly 4 digits."); return; }
                if (!p1.equals(p2))        { showErr("PINs do not match."); return; }
                submitApplication(p1);
            });
        return panel;
    }

    // ================================================================
    // DB Submission
    // ================================================================
    private void submitApplication(String plainPin) {
        Conn db = new Conn();
        try {
            db.c.setAutoCommit(false);

            // 1. Insert customer
            PreparedStatement cust = db.c.prepareStatement(
                "INSERT INTO customers (first_name, middle_name, last_name, date_of_birth, gender, " +
                "marital_status, national_id, kra_pin, id_type, source_of_funds, phone_number, email, " +
                "county, town, occupation, employer, monthly_income) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                PreparedStatement.RETURN_GENERATED_KEYS);
            cust.setString(1,  tfFirst.getText().trim());
            cust.setString(2,  tfMiddle.getText().trim().isEmpty() ? null : tfMiddle.getText().trim());
            cust.setString(3,  tfLast.getText().trim());
            cust.setString(4,  tfDob.getText().trim());
            cust.setString(5,  (String) cbGender.getSelectedItem());
            cust.setString(6,  (String) cbMarital.getSelectedItem());
            cust.setString(7,  tfNationalId.getText().trim());
            cust.setString(8,  tfKraPin.getText().trim().toUpperCase());
            cust.setString(9,  (String) cbIdType.getSelectedItem());
            cust.setString(10, (String) cbSourceOfFunds.getSelectedItem());
            cust.setString(11, tfPhone.getText().trim());
            cust.setString(12, tfEmail.getText().trim().isEmpty() ? null : tfEmail.getText().trim());
            cust.setString(13, (String) cbCounty.getSelectedItem());
            cust.setString(14, (String) cbTown.getSelectedItem());
            cust.setString(15, tfOccupation.getText().trim().isEmpty() ? null : tfOccupation.getText().trim());
            cust.setString(16, tfEmployer.getText().trim().isEmpty()   ? null : tfEmployer.getText().trim());
            String incStr = tfIncome.getText().trim();
            if (incStr.isEmpty()) cust.setNull(17, java.sql.Types.DECIMAL);
            else                  cust.setBigDecimal(17, new java.math.BigDecimal(incStr));
            cust.executeUpdate();

            ResultSet genKeys = cust.getGeneratedKeys();
            genKeys.next();
            int customerId = genKeys.getInt(1);

            // 2. Generate account number and card number
            String accountNumber = generateAccountNumber();
            String cardNumber    = generateCardNumber();
            String pinHash       = TransactionDAO.sha256(plainPin);

            // 3. Insert account
            PreparedStatement acc = db.c.prepareStatement(
                "INSERT INTO accounts (account_number, customer_id, account_type, card_number, pin, balance) " +
                "VALUES (?,?,?,?,?,0.00)");
            acc.setString(1, accountNumber);
            acc.setInt(2,    customerId);
            acc.setString(3, (String) cbAccountType.getSelectedItem());
            acc.setString(4, cardNumber);
            acc.setString(5, pinHash);
            acc.executeUpdate();

            // 4. Insert users row if online banking selected
            if (chkOnlineBanking.isSelected()) {
                String username    = "HB" + accountNumber.substring(accountNumber.length() - 6);
                String defaultPass = TransactionDAO.sha256(tfPhone.getText().trim().substring(tfPhone.getText().trim().length() - 4) + plainPin);
                PreparedStatement usr = db.c.prepareStatement(
                    "INSERT INTO users (username, account_number, password_hash) VALUES (?,?,?)");
                usr.setString(1, username);
                usr.setString(2, accountNumber);
                usr.setString(3, defaultPass);
                usr.executeUpdate();
            }

            db.c.commit();

            JOptionPane.showMessageDialog(this,
                "<html><b>✅ Account Created Successfully!</b><br><br>" +
                "<b>Account Number:</b> " + accountNumber + "<br>" +
                "<b>Card Number:</b>    " + cardNumber    + "<br>" +
                "<b>ATM PIN:</b>        " + plainPin      + "<br><br>" +
                "<i>Please keep this information safe.<br>" +
                "Your PIN is stored securely (SHA-256 hashed).</i></html>",
                "Registration Complete", JOptionPane.INFORMATION_MESSAGE);

            mainFrame.cardLayout.show(mainFrame.mainPanel, "Login");

        } catch (Exception ex) {
            ex.printStackTrace();
            try { db.c.rollback(); } catch (Exception ignored) {}
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            try { db.c.setAutoCommit(true); } catch (Exception ignored) {}
        }
    }

    // ================================================================
    // Helpers
    // ================================================================
    private String generateAccountNumber() {
        return "HB" + System.currentTimeMillis() % 100_000_000L;
    }

    private String generateCardNumber() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder("4");   // Visa-style
        for (int i = 0; i < 15; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }

    private RoundedTextField roundField() {
        RoundedTextField f = new RoundedTextField();
        f.setPreferredSize(new Dimension(220, 36));
        return f;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void sectionTitle(JPanel p, GridBagConstraints g, int row, String text) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 4;
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(27, 79, 114));
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 218, 235)));
        p.add(lbl, g);
        g.gridwidth = 1;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row,
                        String lbl1, Component c1, String lbl2, Component c2) {
        g.gridx = 0; g.gridy = row; p.add(label(lbl1), g);
        g.gridx = 1;               p.add(c1, g);
        g.gridx = 2;               p.add(label(lbl2), g);
        g.gridx = 3;               p.add(c2, g);
    }

    private void navButtons(JPanel p, GridBagConstraints g, int row,
                            Runnable backAction, String nextLabel,
                            Runnable backRun, Runnable nextRun) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 4;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        if (backAction != null) {
            RoundedButton back = new RoundedButton("← Back");
            back.setFillColor(Color.GRAY);
            back.addActionListener(e -> backRun.run());
            btnPanel.add(back);
        }

        RoundedButton next = new RoundedButton(nextLabel);
        next.setFillColor(new Color(27, 79, 114));
        next.addActionListener(e -> nextRun.run());
        btnPanel.add(next);
        p.add(btnPanel, g);
        g.gridwidth = 1;
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
