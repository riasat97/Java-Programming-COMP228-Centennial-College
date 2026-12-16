package com.rn.finalexam.model;

/**
 * Core entity #2: Vehicle model linked to a customer via customerId,
 * with model-level validation for registration plate and make/model.
 */
public class Vehicle {

    private String customerId;
    private String vehicleRegistration;
    private String vehicleModel;

    public Vehicle(String customerId, String vehicleRegistration, String vehicleModel) {
        setCustomerId(customerId);
        setVehicleRegistration(vehicleRegistration);
        setVehicleModel(vehicleModel);
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID is required for the vehicle.");
        }
        String clean = customerId.trim();
        if (clean.length() > 20) {
            throw new IllegalArgumentException("Customer ID must not exceed 20 characters.");
        }
        this.customerId = clean;
    }

    public String getVehicleRegistration() {
        return vehicleRegistration;
    }

    public void setVehicleRegistration(String vehicleRegistration) {
        if (vehicleRegistration == null || vehicleRegistration.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle Registration Number is required.");
        }
        String clean = vehicleRegistration.trim().toUpperCase();
        if (!clean.matches("^[A-Z0-9][A-Z0-9\\- ]{1,19}$")) {
            throw new IllegalArgumentException(
                    "Invalid Vehicle Registration. Use 2–20 letters/numbers (e.g., ABCD-123).");
        }
        this.vehicleRegistration = clean;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        if (vehicleModel == null || vehicleModel.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle Make and Model is required.");
        }
        String clean = vehicleModel.trim();
        if (clean.length() > 100) {
            throw new IllegalArgumentException("Vehicle Make and Model must not exceed 100 characters.");
        }
        this.vehicleModel = clean;
    }
}