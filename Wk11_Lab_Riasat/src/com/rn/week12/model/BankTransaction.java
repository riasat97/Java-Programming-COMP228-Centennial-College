package com.rn.week12.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable model class representing a single row from the transactions table.
 */
public class BankTransaction {

    private final long transactionId;
    private final String transactionType;
    private final BigDecimal amount, balanceAfter;
    private final LocalDateTime transactionTime;

    public BankTransaction(long id, String type, BigDecimal amount,
                           BigDecimal balance, LocalDateTime time) {
        if (id <= 0) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction type cannot be blank.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive.");
        }
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance after transaction cannot be negative.");
        }
        if (time == null) {
            throw new IllegalArgumentException("Transaction timestamp is required.");
        }
        this.transactionId = id;
        this.transactionType = type;
        this.amount = amount;
        this.balanceAfter = balance;
        this.transactionTime = time;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }
}