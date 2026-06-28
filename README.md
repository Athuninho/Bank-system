# Muheza Bank — ATM Simulator & Bank Management System

A production-quality Java desktop banking application tailored for the Kenyan market, built with **Java Swing + FlatLaf** and a **MySQL** backend.

---

## ✨ Features

### Core ATM Features
| Feature | Description |
|---|---|
| 💰 Deposit | Credit cash to your account |
| 💸 Cash Withdrawal | Debit any amount (with balance check) |
| ⚡ Fast Cash | Quick-select preset amounts (500 – 20,000) |
| 📊 Balance Enquiry | Real-time available balance display |
| 📋 Mini Statement | Last 10 transactions — color-coded, running balance, KES formatted |

### Kenyan Banking Features
| Feature | Description |
|---|---|
| 📱 M-Pesa Withdrawal | Simulated STK Push to any Safaricom/Airtel/Telkom number, fees per M-Pesa tariff |
| 📱 M-Pesa Paybill | Simulate incoming deposits via Paybill 247247 |
| 🔄 PesaLink Transfer | Transfer to Equity, KCB, Co-op, Absa, NCBA, DTB, Family, I&M |
| 🔄 Internal Transfer | Transfer within Muheza Bank with PIN verification |
| 📡 Airtime Top-Up | Buy airtime with live network auto-detection |
| 🏛 NHIF Payments | Pay KES 500 NHIF contributions |
| 🏛 NSSF Payments | Pay KES 200+ NSSF contributions |

### KYC & Compliance (Signup Wizard)
- **3-step account opening** with: Personal Details, KYC Details, Account Type
- **KRA PIN validation** — Format: `A000000000B`
- **ID Type selector** — National ID / Passport / Military ID / Alien Card
- **47 Kenyan Counties** dropdown
- **Source of Funds** declaration
- **15% WHT notice** displayed during registration
- KYC stored in dedicated `kyc_details` table

---

## 🛠 Tech Stack

- **Language:** Java 17+
- **UI:** Java Swing + [FlatLaf 3.4](https://www.formdev.com/flatlaf/)
- **Database:** MySQL 8.0
- **Build:** Maven 3.8+

---

## ⚙️ Setup Instructions

### 1. Prerequisites
- JDK 17 or higher
- MySQL Server 8.0
- Maven 3.8+
- IntelliJ IDEA / NetBeans / VS Code with Java extension

### 2. Database Setup
```bash
mysql -u root -p < database.sql
```
This creates the `bankmanagementsystem` database with all tables:
- `signup`, `signup2`, `signup3` — Account registration
- `login` — Authentication
- `transactions` — All financial transactions
- `kyc_details` — KRA PIN, ID type, county, source of funds
- `mpesa_tariffs` — M-Pesa fee brackets (pre-populated)

### 3. Configure Database Credentials
Edit `src/ASimulatorSystem/db/Conn.java`:
```java
c = DriverManager.getConnection(
    "jdbc:mysql:///bankmanagementsystem",
    "YOUR_DB_USER",       // ← change this
    "YOUR_DB_PASSWORD"    // ← change this
);
```

### 4. Build & Run
```bash
mvn compile
mvn exec:java -Dexec.mainClass="ASimulatorSystem.ui.MainFrame"
```
Or open the project in your IDE and run `MainFrame.java` as the main class.

---

## 📁 Project Structure

```
src/ASimulatorSystem/
├── ui/
│   ├── MainFrame.java          ← App entry point, CardLayout host
│   ├── Login.java              ← Split-panel login (branding + form)
│   ├── Signup.java             ← 3-step KYC wizard
│   ├── Dashboard.java          ← Main ATM menu (3×3 grid)
│   ├── Transactions.java       ← Deposit / Withdraw / Fast Cash / Balance
│   ├── MobileMoney.java        ← M-Pesa STK push + Paybill simulation
│   ├── Transfers.java          ← Internal & PesaLink fund transfers
│   ├── AirtimeTopup.java       ← Airtime with network auto-detection
│   ├── GovernmentPayments.java ← NHIF & NSSF payments
│   ├── MiniStatement.java      ← Styled last-10 transactions table
│   └── components/
│       ├── RoundedButton.java
│       ├── RoundedTextField.java
│       └── NavBar.java
├── db/
│   ├── Conn.java               ← MySQL connection
│   └── TransactionDAO.java     ← All DB operations
├── model/
│   ├── Account.java
│   └── Transaction.java
└── util/
    ├── Validator.java          ← KRA PIN, phone, ID, amount validation
    ├── Formatter.java          ← KES currency formatting
    └── FeeCalculator.java      ← M-Pesa & PesaLink fee logic
```

---

## 🎨 Design System

| Token | Value | Usage |
|---|---|---|
| Primary Blue | `#1B4F72` | Buttons, Headers, NavBar |
| Accent Green | `#27AE60` | M-Pesa, Success, Deposits |
| Danger Red | `#E74C3C` | Debits, Logout, Errors |
| Surface | `#F4F6F9` | Panel backgrounds |
| Text | `#1A1A2E` | Body text |

---

## 📋 Transaction Types Logged

| Type | Screen |
|---|---|
| `CASH` | Deposit / Withdraw / Fast Cash |
| `MPESA_WITHDRAWAL` | M-Pesa Withdraw |
| `MPESA_DEPOSIT` | M-Pesa Paybill Simulation |
| `INTERNAL_TRANSFER` | Within Muheza Bank |
| `PESALINK_TRANSFER` | PesaLink to other banks |
| `AIRTIME_PURCHASE` | Airtime Top-Up |
| `GOVERNMENT_PAYMENT` | NHIF / NSSF |

---

*Muheza Bank — Banking Made Simple. © 2026*
