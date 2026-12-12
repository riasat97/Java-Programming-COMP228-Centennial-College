-- ============================================================================
-- COMP228 - Java Programming | Week 13 Lab Work (Lab 6)
-- JavaFX Lotto Number Generator
-- Student: Riasat Raihan Noor
-- ============================================================================

CREATE DATABASE IF NOT EXISTS lotto_db;
USE lotto_db;

DROP TABLE IF EXISTS lotto_results;

CREATE TABLE lotto_results (
    run_id INT AUTO_INCREMENT PRIMARY KEY,
    minimum_number INT NOT NULL,
    maximum_number INT NOT NULL,
    quantity INT NOT NULL,
    generated_numbers VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SELECT * FROM lotto_results;