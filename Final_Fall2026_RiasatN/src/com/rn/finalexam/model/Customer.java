package com.rn.finalexam.model;

/**
 * Core entity #1: Customer model with getters, setters, and model-level validation.
 */
public class Customer {

    private String customerId;
    private String customerName;
    private String phoneNumber;

    public Customer(String customerId, String customerName, String phoneNumber) {
        setCustomerId(customerId);
        setCustomerName(customerName);
        setPhoneNumber(phoneNumber);
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID is required.");
        }
        String clean = customerId.trim();
        if (clean.length() > 20) {
            throw new IllegalArgumentException("Customer ID must not exceed 20 characters.");
        }
        this.customerId = clean;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer Name is required.");
        }
        String clean = customerName.trim();
        if (clean.length() > 100) {
            throw new IllegalArgumentException("Customer Name must not exceed 100 characters.");
        }
        this.customerName = clean;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone Number is required.");
        }
        String clean = phoneNumber.trim();
        String digitsOnly = clean.replaceAll("\\D", "");
        if (!clean.matches("^[+]?[\\d\\s\\-()]{7,20}$")
                || digitsOnly.length() < 10 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException(
                    "Invalid Phone Number. Enter 10–15 digits (e.g., 416-555-0192).");
        }
        this.phoneNumber = clean;
    }
}