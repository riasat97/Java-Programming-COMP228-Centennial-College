package com.rn.finalexam.model;

import java.time.LocalDate;

/**
 * Core entity #3: Appointment model binding Customer, Vehicle, Service Type,
 * Appointment Date, and Appointment Time with model-level validation.
 */
public class Appointment {

    private int bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private String serviceType;
    private LocalDate appointmentDate;
    private String appointmentTime;

    /**
     * Constructor for creating a NEW booking (rejects dates earlier than today).
     */
    public Appointment(Customer customer, Vehicle vehicle, String serviceType,
                       LocalDate appointmentDate, String appointmentTime) {
        this.bookingId = 0;
        setCustomer(customer);
        setVehicle(vehicle);
        setServiceType(serviceType);
        setAppointmentDate(appointmentDate, true);
        setAppointmentTime(appointmentTime);
    }

    /**
     * Constructor for loading an EXISTING booking from MySQL.
     */
    public Appointment(int bookingId, Customer customer, Vehicle vehicle, String serviceType,
                       LocalDate appointmentDate, String appointmentTime) {
        setBookingId(bookingId);
        setCustomer(customer);
        setVehicle(vehicle);
        setServiceType(serviceType);
        setAppointmentDate(appointmentDate, false);
        setAppointmentTime(appointmentTime);
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        if (bookingId < 0) {
            throw new IllegalArgumentException("Booking ID cannot be negative.");
        }
        this.bookingId = bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer details are required.");
        }
        this.customer = customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle details are required.");
        }
        this.vehicle = vehicle;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        if (serviceType == null || serviceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Service Type is required.");
        }
        String clean = serviceType.trim();
        if (clean.length() > 50) {
            throw new IllegalArgumentException("Service Type must not exceed 50 characters.");
        }
        this.serviceType = clean;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate, boolean rejectPastDate) {
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment Date is required.");
        }
        if (rejectPastDate && appointmentDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Appointment Date cannot be earlier than today (" + LocalDate.now() + ").");
        }
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        if (appointmentTime == null || appointmentTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment Time is required.");
        }
        String clean = appointmentTime.trim();
        if (!clean.matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
            throw new IllegalArgumentException(
                    "Invalid Appointment Time. Use 24-hour HH:mm format (e.g., 09:00 or 14:30).");
        }
        this.appointmentTime = clean;
    }
}