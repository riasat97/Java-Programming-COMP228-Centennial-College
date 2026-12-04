package com.rn.week12.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralizes JDBC connection configuration for campus_atm_db.
 * Update DB_USER and DB_PASSWORD if your local MySQL credentials differ.
 */
public final class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/campus_atm_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}