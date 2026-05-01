package com.banking.service;

import com.banking.db.DatabaseConnection;
import com.banking.exceptions.AccountNotFoundException;
import com.banking.exceptions.InsufficientFundsException;
import com.banking.model.Account;
import com.banking.model.Transaction;

import java.util.ArrayList;
import java.util.List;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class BankingService {

    public void transferFunds(String fromAccount, String toAccount, BigDecimal amount) 
            throws InsufficientFundsException, AccountNotFoundException, SQLException, ClassNotFoundException {
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            
            // Start transaction
            conn.setAutoCommit(false);

            // 1. Check source account balance
            BigDecimal fromBalance = checkBalance(conn, fromAccount);
            if (fromBalance.compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds in account: " + fromAccount);
            }

            // 2. Check destination account exists
            checkBalance(conn, toAccount); // Throws AccountNotFoundException if it doesn't exist

            // 3. Deduct from source
            updateBalance(conn, fromAccount, amount.negate());

            // 4. Add to destination
            updateBalance(conn, toAccount, amount);

            // 5. Record transaction
            recordTransaction(conn, fromAccount, toAccount, amount);

            // Commit transaction
            conn.commit();
        } catch (SQLException | AccountNotFoundException | InsufficientFundsException e) {
            // Rollback transaction on any error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e; // rethrow to handle in servlet
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // reset default
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private BigDecimal checkBalance(Connection conn, String accountNo) throws SQLException, AccountNotFoundException {
        String query = "SELECT balance FROM accounts WHERE account_no = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, accountNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                } else {
                    throw new AccountNotFoundException("Account not found: " + accountNo);
                }
            }
        }
    }

    private void updateBalance(Connection conn, String accountNo, BigDecimal amount) throws SQLException {
        String query = "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setBigDecimal(1, amount);
            stmt.setString(2, accountNo);
            stmt.executeUpdate();
        }
    }

    public List<Account> getAllAccounts() throws SQLException, ClassNotFoundException {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT account_no, owner_name, balance, password FROM accounts ORDER BY account_no";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                accounts.add(new Account(
                        rs.getString("account_no"),
                        rs.getString("owner_name"),
                        rs.getBigDecimal("balance"),
                        rs.getString("password")
                ));
            }
        }
        return accounts;
    }

    public Account getAccount(String accountNo) throws SQLException, ClassNotFoundException {
        String query = "SELECT account_no, owner_name, balance, password FROM accounts WHERE account_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, accountNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("account_no"),
                            rs.getString("owner_name"),
                            rs.getBigDecimal("balance"),
                            rs.getString("password")
                    );
                }
            }
        }
        return null;
    }

    public Account authenticate(String accountNo, String password) throws SQLException, ClassNotFoundException {
        Account account = getAccount(accountNo);
        if (account != null && account.getPassword().equals(password)) {
            return account;
        }
        return null;
    }

    private void recordTransaction(Connection conn, String fromAccount, String toAccount, BigDecimal amount) throws SQLException {
        String query = "INSERT INTO transactions (from_account, to_account, amount) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, fromAccount);
            stmt.setString(2, toAccount);
            stmt.setBigDecimal(3, amount);
            stmt.executeUpdate();
        }
    }

    public List<Transaction> getTransactionsForAccount(String accountNo) throws SQLException, ClassNotFoundException {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT id, from_account, to_account, amount, transaction_date FROM transactions " +
                       "WHERE from_account = ? OR to_account = ? ORDER BY transaction_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, accountNo);
            stmt.setString(2, accountNo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(new Transaction(
                            rs.getInt("id"),
                            rs.getString("from_account"),
                            rs.getString("to_account"),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("transaction_date")
                    ));
                }
            }
        }
        return transactions;
    }
}
