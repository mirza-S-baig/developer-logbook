package com.logbook;

public class Main {
    public static void main(String[] args) {
        int exitCode = 0;
        try {
            DatabaseManager.initialize();
            Operations operations = new Operations();
            operations.createLogsTable();
            new LogbookUI(new Operations.LogOperations()).run();
        } catch (Exception e) {
            System.err.println(
                "Failed to start Developer Logbook: " + e.getMessage());
            exitCode = 1;
        } finally {
            DatabaseManager.close();
        }
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
