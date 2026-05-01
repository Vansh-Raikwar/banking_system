CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE IF NOT EXISTS accounts (
    account_no VARCHAR(20) PRIMARY KEY,
    owner_name VARCHAR(100) NOT NULL,
    balance DECIMAL(15, 2) NOT NULL
);

-- Insert dummy data
INSERT IGNORE INTO accounts (account_no, owner_name, balance) VALUES 
('ACC1001', 'Alice Smith', 5000.00),
('ACC1002', 'Bob Johnson', 3000.00),
('ACC1003', 'Charlie Brown', 1500.00);
