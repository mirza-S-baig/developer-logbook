package com.logbook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Operations {

    // Create logs table
    public void createLogsTable() throws SQLException {
        Connection connection = DatabaseManager.getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        if (previousAutoCommit) {
            connection.setAutoCommit(false);
        }
        SQLException failure = null;
        try (Statement statement = connection.createStatement()) {
            if (!tableExists(connection, "logs")) {
                statement.execute(createLogsSql("logs"));
            } else if (tableHasColumn(connection, "updated_at")) {
                if (tableExists(connection, "logs_recreated")) {
                    throw new SQLException(
                        "Cannot migrate logs: reserved migration table exists.");
                }
                statement.execute(createLogsSql("logs_recreated"));
                statement.executeUpdate("""
                    INSERT INTO logs_recreated (id, title, content, created_at)
                    SELECT id, title, content,
                           COALESCE(created_at, CURRENT_TIMESTAMP)
                    FROM logs
                    """);
                statement.execute("DROP TABLE logs");
                statement.execute("ALTER TABLE logs_recreated RENAME TO logs");
            }
            if (previousAutoCommit) {
                connection.commit();
            }
        } catch (SQLException e) {
            failure = e;
            if (previousAutoCommit) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }
            throw e;
        } finally {
            if (previousAutoCommit) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException restoreError) {
                    if (failure != null) {
                        failure.addSuppressed(restoreError);
                    } else {
                        throw restoreError;
                    }
                }
            }
        }
    }

    private static String createLogsSql(String tableName) {
        return """
            CREATE TABLE %s (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
            """.formatted(tableName);
    }

    private static boolean tableExists(Connection connection, String name)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT 1 FROM sqlite_master
                WHERE type = 'table' AND name = ? COLLATE NOCASE
                """)) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static boolean tableHasColumn(Connection connection, String name)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("PRAGMA table_info(logs)")) {
            while (rows.next()) {
                if (name.equalsIgnoreCase(rows.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    // Single log row returned to the UI
    public static class LogEntry {
        public final int id;
        public final String title;
        public final String content;
        public final String createdAt;

        public LogEntry(int id, String title, String content, String createdAt) {
            this.id = id;
            this.title = title;
            this.content = content == null ? "" : content;
            this.createdAt = createdAt == null ? "" : createdAt;
        }
    }

    // Outcome of a create / delete operation
    public static class LogResult {
        public final boolean success;
        public final String message;

        public LogResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    // Log operations
    public static class LogOperations {
        // Create a log
        public LogResult createLog(String title, String content) {
            String safeTitle = title == null ? "" : title.trim();
            if (safeTitle.isEmpty()) {
                return new LogResult(false, "Title cannot be empty.");
            }
            String sql = """
                INSERT INTO logs (title, content)
                VALUES (?, ?)
                """;
            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {
                ps.setString(1, safeTitle);
                ps.setString(2, content == null ? "" : content);
                ps.executeUpdate();
                return new LogResult(true, "Log created successfully!");
            } catch (SQLException e) {
                return new LogResult(false, "Could not create log: " +
                    e.getMessage());
            }
        }

        // View all logs
        public List<LogEntry> viewLogs() throws SQLException {
            String sql = """
                SELECT id, title, content, created_at FROM logs
                ORDER BY created_at DESC, id DESC
                """;
            List<LogEntry> logs = new ArrayList<>();
            try (
                PreparedStatement ps =
                    DatabaseManager.getConnection()
                        .prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {
                while (rs.next()) {
                    logs.add(new LogEntry(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("created_at")
                    ));
                }
            }
            return logs;
        }

        // Get a single log by ID
        public LogEntry getLog(int id) throws SQLException {
            String sql = """
                SELECT id, title, content, created_at
                FROM logs WHERE id = ?
                """;
            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new LogEntry(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("created_at")
                        );
                    }
                }
            }
            return null;
        }

        // Delete a log using ID
        public LogResult deleteLog(int id) {
            String sql = "DELETE FROM logs WHERE id = ?";
            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    return new LogResult(true,
                        "Log deleted successfully!");
                }
                return new LogResult(false, "Log not found!");
            } catch (SQLException e) {
                return new LogResult(false, "Could not delete log: " +
                    e.getMessage());
            }
        }

    }
}
