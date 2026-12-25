
package com.logbook;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final Path DATA_DIR = Paths.get("data");
    private static final String DATABASE_NAME = "logbook.db";

    private static Connection connection;

    // Initialize database
    public static synchronized void initialize() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }

        try {
            Path dataDirectory = DATA_DIR.toAbsolutePath().normalize();
            Files.createDirectories(dataDirectory);
            if (Files.isSymbolicLink(dataDirectory)) {
                throw new IOException("The data directory cannot be a symlink.");
            }
            setOwnerOnly(dataDirectory, "rwx------");

            Path databasePath = dataDirectory.resolve(DATABASE_NAME);
            createPrivateDatabaseFile(databasePath);

            Connection newConnection = DriverManager.getConnection(
                "jdbc:sqlite:" + databasePath);

            try (Statement stmt = newConnection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
                setOwnerOnly(databasePath, "rw-------");
            } catch (Exception e) {
                try {
                    newConnection.close();
                } catch (SQLException closeError) {
                    e.addSuppressed(closeError);
                }
                throw e;
            }
            connection = newConnection;
        } catch (Exception e) {
            throw new SQLException("Database initialization failed", e);
        }
    }

    private static void createPrivateDatabaseFile(Path databasePath)
            throws IOException {
        if (Files.exists(databasePath, LinkOption.NOFOLLOW_LINKS)) {
            if (Files.isSymbolicLink(databasePath) ||
                !Files.isRegularFile(databasePath, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("The database path must be a regular file.");
            }
            setOwnerOnly(databasePath, "rw-------");
            return;
        }

        try {
            Files.createFile(databasePath,
                PosixFilePermissions.asFileAttribute(
                    PosixFilePermissions.fromString("rw-------")));
        } catch (UnsupportedOperationException e) {
            try {
                Files.createFile(databasePath);
            } catch (FileAlreadyExistsException ignored) {
                // Another local process created the file first; validate below.
            }
        } catch (FileAlreadyExistsException ignored) {
            // Another local process created the file first; validate below.
        }

        if (Files.isSymbolicLink(databasePath) ||
            !Files.isRegularFile(databasePath, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("The database path must be a regular file.");
        }
        setOwnerOnly(databasePath, "rw-------");
    }

    private static void setOwnerOnly(Path path, String permissions)
            throws IOException {
        try {
            Files.setPosixFilePermissions(path,
                PosixFilePermissions.fromString(permissions));
        } catch (UnsupportedOperationException ignored) {
            // POSIX permissions are unavailable on this filesystem.
        }
    }

    // Get current connection
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            initialize();
        }

        return connection;
    }

    // Close database connection
    public static synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
