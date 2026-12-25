
package com.logbook;

import java.sql.*;

public class Operations {

    // Create logs table
    public void createLogsTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
            """;
        try {
            DatabaseManager.executeSQL(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Log operations
    public static class LogOperations {
        // Create a log
        public void createLog(String title, String content) {
            String sql = """
                INSERT INTO logs (title, content)
                VALUES (?, ?)
                """;
            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {
                ps.setString(1, title);
                ps.setString(2, content);
                ps.executeUpdate();
                System.out.println("Log created successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // View all logs
        public void viewLogs() {
            String sql = """
                SELECT * FROM logs
                ORDER BY created_at DESC, id DESC
                """;
            try (
                PreparedStatement ps =
                    DatabaseManager.getConnection()
                        .prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
            ) {
                System.out.print("\nLog History\n");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.println("==============================");
                    System.out.println("ID: " +
                        rs.getInt("id"));
                    System.out.println("Title: " +
                        rs.getString("title"));
                    System.out.println("Created: " +
                        rs.getString("created_at"));
                    System.out.println("Updated: " +
                        rs.getString("updated_at"));
                    System.out.println("Content: " +
                        rs.getString("content"));
                    System.out.println("==============================");
                }
                if (!found) {
                    System.out.println("No logs found!");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Delete a log using ID
        public void deleteLog(int id) {

            String sql = "DELETE FROM logs WHERE id = ?";

            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {

                ps.setInt(1, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Log deleted successfully!");
                } else {
                    System.out.println("Log not found!");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Update a log
        public void updateLog(
                int id, String title, String content) {

            String sql = """
                UPDATE logs
                SET title = ?,
                    content = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

            try (PreparedStatement ps =
                     DatabaseManager.getConnection()
                         .prepareStatement(sql)) {

                ps.setString(1, title);
                ps.setString(2, content);
                ps.setInt(3, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Log updated successfully!");
                } else {
                    System.out.println("Log not found!");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
