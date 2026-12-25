package com.logbook;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Operations {

    // Create logs table
    public void createLogsTable() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
            """;
        DatabaseManager.executeSQL(sql);
    }

    // Single log row returned to the UI
    public static class LogEntry {
        public final int id;
        public final String title;
        public final String content;
        public final String createdAt;
        public final String updatedAt;

        public LogEntry(int id, String title, String content,
                        String createdAt, String updatedAt) {
            this.id = id;
            this.title = title;
            this.content = content == null ? "" : content;
            this.createdAt = createdAt == null ? "" : createdAt;
            this.updatedAt = updatedAt == null ? "" : updatedAt;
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
                SELECT * FROM logs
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
                        rs.getString("created_at"),
                        rs.getString("updated_at")
                    ));
                }
            }
            return logs;
        }

        // Get a single log by ID
        public LogEntry getLog(int id) throws SQLException {
            String sql = "SELECT * FROM logs WHERE id = ?";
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
                            rs.getString("created_at"),
                            rs.getString("updated_at")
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
