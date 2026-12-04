-- COMP228 Lab: Campus Bank ATM Banking Simulator (Educational Simulation Only)
CREATE DATABASE IF NOT EXISTS campus_atm_db;
USE campus_atm_db;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- Fictional sample accounts (PINs stored as SHA-256 hashes)
-- Account 1001-2001 | PIN: 1234 | Balance: $500.00
-- Account 1001-2002 | PIN: 5678 | Balance: $1250.00
-- Account 1001-2003 | PIN: 4321 | Balance: $300.00
INSERT INTO accounts (account_number, customer_name, pin_hash, balance) VALUES
('1001-2001', 'Alex Rivera', SHA2('1234', 256), 500.00),
('1001-2002', 'Priya Patel', SHA2('5678', 256), 1250.00),
('1001-2003', 'Jordan Kim',  SHA2('4321', 256), 300.00);

-- Opening transaction history rows
INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES
(1, 'DEPOSIT', 500.00, 500.00),
(2, 'DEPOSIT', 1250.00, 1250.00),
(3, 'DEPOSIT', 300.00, 300.00);

SELECT account_id, account_number, customer_name, balance, created_at FROM accounts;
SELECT * FROM transactions;