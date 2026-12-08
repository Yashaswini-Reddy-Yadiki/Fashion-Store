package com.fashionstore.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final Properties CONFIG = loadConfig();

    private static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }
        return props;
    }

    public static String getConfigValue(String envKey, String propKey) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String prop = CONFIG.getProperty(propKey);
        return prop == null ? "" : prop.trim();
    }

    // Establish database connection
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found. Check Maven dependencies.", e);
        }

        String url = getConfigValue("FASHIONSTORE_DB_URL", "db.url");
        String username = getConfigValue("FASHIONSTORE_DB_USER", "db.username");
        String password = getConfigValue("FASHIONSTORE_DB_PASSWORD", "db.password");

        if (url.isEmpty() || username.isEmpty()) {
            throw new SQLException("Database configuration is missing. Check db.properties or environment variables.");
        }

        return DriverManager.getConnection(url, username, password);
    }
}
