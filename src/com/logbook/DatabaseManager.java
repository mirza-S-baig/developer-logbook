
package com.logbook;

import java.sql.*;
import java.nio.file.*;

public class DatabaseManager {

    private static final String DATA_DIR = "data";
    private static final String DATABASE_NAME = "logbook.db";

    private static Connection connection;

    // Initialize database
    public static void initialize() throws SQLException {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));

            String url = "jdbc:sqlite:" +
                         DATA_DIR + "/" + DATABASE_NAME;

            connection = DriverManager.getConnection(url);

            // Enable foreign keys (useful for future relationships)
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("Database connected successfully!");

        } catch (Exception e) {
            throw new SQLException("Database initialization failed", e);
        }
    }

    // Get current connection
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            initialize();
        }

        return connection;
    }

    // Execute CREATE, INSERT, UPDATE, DELETE statements
    public static void executeSQL(String sql) throws SQLException {
        try (Statement stmt = getConnection().createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    // Close database connection
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
