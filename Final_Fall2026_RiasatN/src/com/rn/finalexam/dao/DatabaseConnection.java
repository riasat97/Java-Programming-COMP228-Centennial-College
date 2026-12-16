package com.rn.finalexam.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Loads JDBC connection settings from local db.properties (ignored by Git)
 * or environment variables so database credentials are never committed.
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        String url;
        String user;
        String password;

        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException ex) {
            // Fallback to environment variables if local db.properties is absent
            url = System.getenv("VEHICLE_DB_URL");
            user = System.getenv("VEHICLE_DB_USER");
            password = System.getenv("VEHICLE_DB_PASSWORD");
        }

        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new SQLException(
                    "Database credentials not configured. Copy db.properties.example to db.properties "
                  + "and set your local MySQL username and password.");
        }

        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }
}