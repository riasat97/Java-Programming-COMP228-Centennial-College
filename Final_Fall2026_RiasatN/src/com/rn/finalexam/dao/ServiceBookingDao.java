package com.rn.finalexam.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.rn.finalexam.model.Appointment;
import com.rn.finalexam.model.Customer;
import com.rn.finalexam.model.Vehicle;

/**
 * Data Access Object for INSERT and SELECT operations on service_booking.
 * Uses PreparedStatement and try-with-resources for all database calls.
 */
public class ServiceBookingDao {

    public int insertAppointment(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO service_booking "
                   + "(customer_id, customer_name, phone_number, vehicle_registration, "
                   + "vehicle_model, service_type, appointment_date, appointment_time) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Customer customer = appointment.getCustomer();
        Vehicle vehicle = appointment.getVehicle();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getCustomerName());
            ps.setString(3, customer.getPhoneNumber());
            ps.setString(4, vehicle.getVehicleRegistration());
            ps.setString(5, vehicle.getVehicleModel());
            ps.setString(6, appointment.getServiceType());
            // Convert Java LocalDate to java.sql.Date for MySQL DATE column
            ps.setDate(7, Date.valueOf(appointment.getAppointmentDate()));
            ps.setString(8, appointment.getAppointmentTime());

            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new SQLException("Booking insert failed: no rows affected.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        }
    }

    public List<Appointment> findAllAppointments() throws SQLException {
        // ORDER BY booking_id DESC places the most recent bookings at the top
        String sql = "SELECT booking_id, customer_id, customer_name, phone_number, "
                   + "vehicle_registration, vehicle_model, service_type, "
                   + "appointment_date, appointment_time "
                   + "FROM service_booking "
                   + "ORDER BY booking_id DESC";

        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String customerId = rs.getString("customer_id");
                Customer customer = new Customer(
                        customerId,
                        rs.getString("customer_name"),
                        rs.getString("phone_number")
                );
                Vehicle vehicle = new Vehicle(
                        customerId,
                        rs.getString("vehicle_registration"),
                        rs.getString("vehicle_model")
                );
                Date sqlDate = rs.getDate("appointment_date");
                LocalDate localDate = sqlDate != null ? sqlDate.toLocalDate() : LocalDate.now();

                appointments.add(new Appointment(
                        rs.getInt("booking_id"),
                        customer,
                        vehicle,
                        rs.getString("service_type"),
                        localDate,
                        rs.getString("appointment_time")
                ));
            }
        }
        return appointments;
    }
}