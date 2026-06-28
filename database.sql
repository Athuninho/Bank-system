-- ============================================================
-- Muheza Bank Management System — Database Schema
-- Real-world Kenyan Bank structure
-- ============================================================

CREATE DATABASE IF NOT EXISTS bankmanagementsystem;
USE bankmanagementsystem;

-- ============================
-- 1. CUSTOMERS
-- ============================
CREATE TABLE IF NOT EXISTS customers (
    customer_id     INT AUTO_INCREMENT PRIMARY KEY,

    -- Personal Information
    first_name      VARCHAR(50)  NOT NULL,
    middle_name     VARCHAR(50),
    last_name       VARCHAR(50)  NOT NULL,

    date_of_birth   DATE         NOT NULL,
    gender          ENUM('Male','Female','Other'),
    marital_status  ENUM('Single','Married','Divorced','Widowed'),

    -- Identity / Compliance (KYC)
    national_id     VARCHAR(20)  NOT NULL UNIQUE,
    kra_pin         VARCHAR(11)  NOT NULL UNIQUE,
    id_type         ENUM('National ID','Passport','Military ID','Alien Card') DEFAULT 'National ID',
    source_of_funds VARCHAR(50),

    -- Contact Information
    phone_number    VARCHAR(15)  NOT NULL UNIQUE,
    email           VARCHAR(100),
    county          VARCHAR(50),
    town            VARCHAR(50),
    postal_address  VARCHAR(100),

    -- Employment / Financial
    occupation      VARCHAR(100),
    employer        VARCHAR(100),
    monthly_income  DECIMAL(12,2),

    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ============================
-- 2. ACCOUNTS
-- ============================
CREATE TABLE IF NOT EXISTS accounts (
    account_number  VARCHAR(20)  PRIMARY KEY,

    customer_id     INT          NOT NULL,

    account_type    ENUM(
        'Savings',
        'Current',
        'Student',
        'Business',
        'Fixed Deposit'
    ) DEFAULT 'Savings',

    card_number     VARCHAR(20)  UNIQUE,
    pin             VARCHAR(255) NOT NULL,        -- SHA-256 in production

    balance         DECIMAL(15,2) DEFAULT 0.00,

    status          ENUM('Active','Dormant','Closed') DEFAULT 'Active',

    opened_on       DATE         DEFAULT (CURRENT_DATE),

    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- ============================
-- 3. TRANSACTIONS
-- ============================
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,

    account_number   VARCHAR(20)  NOT NULL,

    transaction_date TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    transaction_type ENUM(
        'Deposit',
        'Withdrawal',
        'Transfer',
        'M-Pesa Deposit',
        'M-Pesa Withdrawal',
        'Airtime Purchase',
        'Government Payment',
        'PesaLink Transfer',
        'Internal Transfer',
        'Fast Cash'
    ) NOT NULL,

    amount           DECIMAL(15,2) NOT NULL,

    recipient_account VARCHAR(20),
    narration         VARCHAR(255),
    transaction_fee   DECIMAL(10,2) DEFAULT 0.00,

    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

-- ============================
-- 4. USERS (Online / ATM Login)
-- ============================
CREATE TABLE IF NOT EXISTS users (
    username         VARCHAR(50)  PRIMARY KEY,

    account_number   VARCHAR(20)  NOT NULL UNIQUE,

    password_hash    VARCHAR(255) NOT NULL,       -- SHA-256 hex

    role             ENUM('Customer','Admin') DEFAULT 'Customer',

    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);

-- ============================
-- 5. M-PESA TARIFF TABLE
-- ============================
CREATE TABLE IF NOT EXISTS mpesa_tariffs (
    min_amount  DECIMAL(10,2),
    max_amount  DECIMAL(10,2),
    fee         DECIMAL(10,2)
);

INSERT INTO mpesa_tariffs VALUES
(100,     499,    11),
(500,     999,    29),
(1000,    1499,   29),
(1500,    2499,   29),
(2500,    3499,   52),
(3500,    4999,   69),
(5000,    7499,   87),
(7500,    9999,   115),
(10000,   14999,  167),
(15000,   19999,  197),
(20000,   35000,  281),
(35001,   50000,  309),
(50001,   150000, 309);
