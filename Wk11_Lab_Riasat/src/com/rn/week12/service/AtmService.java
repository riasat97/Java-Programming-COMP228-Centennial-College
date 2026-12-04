package com.rn.week12.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.rn.week12.dao.AccountDao;
import com.rn.week12.dao.DatabaseConnection;
import com.rn.week12.dao.TransactionDao;
import com.rn.week12.model.Account;
import com.rn.week12.model.BankTransaction;
import com.rn.week12.model.Login;

/**
 * Service layer bridging the JavaFX UI (MainApp) and the DAO layer.
 * Enforces business validation and executes deposits/withdrawals atomically
 * using database transactions with SELECT ... FOR UPDATE row-level locking.
 */
public class AtmService {

    private final AccountDao accounts = new AccountDao();
    private final TransactionDao transactions = new TransactionDao();

    public Account login(String number, String pin) throws SQLException {
        Login credentials = new Login(number, pin);
        return accounts.findByCredentials(credentials.getAcctNo(), credentials.getPin());
    }

    public Account getAccount(int id) throws SQLException {
        Account acc = accounts.findById(id);
        if (acc == null) {
            throw new SQLException("Account not found.");
        }
        return acc;
    }

    public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
        return transactions.findRecentByAccountId(id);
    }

    public Account deposit(int id, BigDecimal amount) throws SQLException {
        validate(amount);
        return process(id, amount, "DEPOSIT", false);
    }

    public Account withdraw(int id, BigDecimal amount) throws SQLException {
        validate(amount);
        return process(id, amount, "WITHDRAWAL", false);
    }

    /**
     * Used by the built-in concurrency test to briefly hold the row lock
     * so two simultaneous withdrawals clearly contend for the same row.
     */
    public Account withdrawForConcurrencyDemo(int id, BigDecimal amount) throws SQLException {
        validate(amount);
        return process(id, amount, "WITHDRAWAL", true);
    }

    private Account process(int id, BigDecimal amount, String type, boolean simulateDelay)
            throws SQLException {
        String lockSql = "SELECT balance FROM accounts WHERE account_id=? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance=? WHERE account_id=?";
        String insertSql = "INSERT INTO transactions(account_id, "
                         + "transaction_type, "
                         + "amount, "
                         + "balance_after) VALUES(?,?,?,?)";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal current;
                try (PreparedStatement p = c.prepareStatement(lockSql)) {
                    p.setInt(1, id);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) {
                            throw new SQLException("Account not found.");
                        }
                        current = r.getBigDecimal("balance");
                    }
                }

                if (simulateDelay) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Transaction was interrupted.");
                    }
                }

                BigDecimal updated;
                if (type.equals("WITHDRAWAL")) {
                    if (current.compareTo(amount) < 0) {
                        throw new SQLException("Insufficient funds. Available balance: $" + current);
                    }
                    updated = current.subtract(amount);
                } else {
                    updated = current.add(amount);
                }

                try (PreparedStatement p = c.prepareStatement(updateSql)) {
                    p.setBigDecimal(1, updated);
                    p.setInt(2, id);
                    if (p.executeUpdate() != 1) {
                        throw new SQLException("Could not update account.");
                    }
                }

                try (PreparedStatement p = c.prepareStatement(insertSql)) {
                    p.setInt(1, id);
                    p.setString(2, type);
                    p.setBigDecimal(3, amount);
                    p.setBigDecimal(4, updated);
                    p.executeUpdate();
                }

                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    c.rollback();
                } catch (SQLException rollback) {
                    ex.addSuppressed(rollback);
                }
                if (ex instanceof SQLException sql) {
                    throw sql;
                }
                throw new SQLException("Transaction failed.", ex);
            }
        }
        return getAccount(id);
    }

    private void validate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Use no more than two decimal places.");
        }
        if (amount.precision() > 12) {
            throw new IllegalArgumentException("Amount is too large.");
        }
    }
}