package com.rn.week12.model;

import java.math.BigDecimal;

/**
 * Immutable model class representing a fictional bank account.
 * Includes model-level validation and masks the account number for UI display.
 */
public class Account {

    private final int accountId;
    private final String accountNumber, customerName;
    private final BigDecimal balance;

    public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive.");
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be blank.");
        }
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be blank.");
        }
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be null or negative.");
        }
        this.accountId = accountId;
        this.accountNumber = accountNumber.trim();
        this.customerName = customerName.trim();
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getMaskedAccountNumber() {
        if (accountNumber.length() <= 4) {
            return "****";
        }
        return "****-" + accountNumber.substring(accountNumber.length() - 4);
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}