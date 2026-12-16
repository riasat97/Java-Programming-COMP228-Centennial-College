-- ============================================================================
-- COMP228 Final Practical Exam (Fall 2026 - Section C)
-- Vehicle Service Booking System | Project: Final_Fall2026_RiasatN
-- ============================================================================

CREATE DATABASE IF NOT EXISTS vehicle_service_db;
USE vehicle_service_db;

DROP TABLE IF EXISTS service_booking;

CREATE TABLE service_booking (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    vehicle_registration VARCHAR(20) NOT NULL,
    vehicle_model VARCHAR(100) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(10) NOT NULL
);

-- Sample seed records (dates remain current relative to today)
INSERT INTO service_booking
    (customer_id, customer_name, phone_number, vehicle_registration, vehicle_model, service_type, appointment_date, appointment_time)
VALUES
    ('CUST-101', 'Alex Rivera', '416-555-0192', 'ABCD-123', '2022 Hyundai Elantra', 'Oil Change', CURDATE(), '09:00'),
    ('CUST-102', 'Priya Patel', '647-555-0148', 'CXTY-884', '2021 Honda Civic', 'Brake Inspection', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00'),
    ('CUST-103', 'Jordan Kim',  '905-555-0175', 'BVRK-402', '2023 Toyota RAV4', 'Tire Service', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00');

-- Useful selection queries (most recent bookings first)
SELECT * FROM service_booking ORDER BY booking_id DESC;
SELECT booking_id, customer_name, vehicle_registration, service_type, appointment_date, appointment_time
FROM service_booking
WHERE service_type = 'Oil Change'
ORDER BY appointment_date ASC;