package com.rn.week12.model;

/**
 * Model class encapsulating login credentials with model-level validation.
 */
public class Login {

    private final String acctNo;
    private final String pin;

    public Login(String acctNo, String pin) {
        if (acctNo == null || acctNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (pin == null || pin.trim().isEmpty()) {
            throw new IllegalArgumentException("PIN is required.");
        }
        String cleanAcct = acctNo.trim();
        String cleanPin = pin.trim();
        if (!cleanPin.matches("\\d{4,6}")) {
            throw new IllegalArgumentException("PIN must be 4 to 6 numeric digits.");
        }
        this.acctNo = cleanAcct;
        this.pin = cleanPin;
    }

    public String getAcctNo() {
        return acctNo;
    }

    public String getPin() {
        return pin;
    }
}