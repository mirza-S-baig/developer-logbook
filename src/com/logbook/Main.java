package com.logbook;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            // Initialize database
            DatabaseManager.initialize();
            // Create table
            Operations operations = new Operations();
            operations.createLogsTable();
            // Initialize log operations
            Operations.LogOperations logOps =
                new Operations.LogOperations();
            System.out.println(
                "\nWelcome to the Developer Logbook!"
            );
            while (true) {
                System.out.println("\nPlease choose an option:");
                System.out.println("1. Create a Log");
                System.out.println("2. View Logs");
                System.out.println("3. Delete a Log");
                System.out.println("4. Update a Log");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");
                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number!");
                    continue;
                }
                switch (choice) {
                    case 1:
                        System.out.print("Enter log title: ");
                        String title = scanner.nextLine();
                        System.out.print("Enter log content: ");
                        String content = scanner.nextLine();
                        logOps.createLog(title, content);
                        break;
                    case 2:
                        logOps.viewLogs();
                        break;
                    case 3:
                        System.out.print("Enter log ID to delete: ");
                        try {
                            int deleteId = Integer.parseInt(
                                scanner.nextLine()
                            );
                            logOps.deleteLog(deleteId);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid log ID!");
                        }
                        break;
                    case 4:
                        System.out.print("Enter log ID to update: ");
                        try {
                            int updateId = Integer.parseInt(
                                scanner.nextLine()
                            );

                            System.out.print("Enter new title: ");
                            String newTitle = scanner.nextLine();
                            System.out.print("Enter new content: ");
                            String newContent = scanner.nextLine();
                            logOps.updateLog(
                                updateId,
                                newTitle,
                                newContent
                            );
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid log ID!");
                        }
                        break;
                    case 5:
                        System.out.println(
                            "Exiting Developer Logbook..."
                        );
                        return;
                    default:
                        System.out.println(
                            "Invalid choice. Please try again."
                        );
                    }
                }

            } catch (Exception e) {
            System.out.println("Application error occurred!");
            e.printStackTrace();
            } finally {
            scanner.close();
            DatabaseManager.close();
        }
    }
}
