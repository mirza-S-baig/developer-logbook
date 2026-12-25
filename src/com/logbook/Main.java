package com.logbook;

import com.logbook.ui.LogbookUI;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
            Operations operations = new Operations();
            operations.createLogsTable();
            new LogbookUI(new Operations.LogOperations()).run();
        } catch (Exception e) {
            System.err.println(
                "Failed to start Developer Logbook: " + e.getMessage());
        } finally {
            DatabaseManager.close();
        }
    }
}
