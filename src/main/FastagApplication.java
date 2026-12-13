package main;

import menu.AdminMenu;
import menu.TransactionMenu;
import menu.UserMenu;
import model.Transaction;
import service.TollService;
import util.ConsolePrinter;
import util.DBConnection;

import java.util.Scanner;

/**
 * Entry point for the FASTag Toll Management System.
 */
public class FastagApplication {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Verify MySQL database connectivity on startup
        if (DBConnection.testConnection()) {
            ConsolePrinter.printSuccess("Connected to MySQL database successfully!");
        } else {
            ConsolePrinter.printError("Could not connect to MySQL database. Check DBConnection settings and ensure MySQL is running.");
            scanner.close();
            return;
        }

        AdminMenu adminMenu = new AdminMenu(scanner);
        UserMenu userMenu = new UserMenu(scanner);
        TransactionMenu transactionMenu = new TransactionMenu(scanner);
        TollService tollService = new TollService();

        // Start with Admin Portal on launch
        adminMenu.showLoginMenu();

        boolean running = true;
        while (running) {
            ConsolePrinter.printHeader("FASTAG TOLL MANAGEMENT SYSTEM");
            System.out.println("1. Admin Portal (Login & Management)");
            System.out.println("2. Vehicle Owner / User Portal");
            System.out.println("3. Process Toll Payment");
            System.out.println("4. View Transaction History");
            System.out.println("5. Exit");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-5): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    adminMenu.showLoginMenu();
                    break;
                case "2":
                    userMenu.showMenu();
                    break;
                case "3":
                    processTollPayment(scanner, tollService);
                    break;
                case "4":
                    transactionMenu.showMenu();
                    break;
                case "5":
                    ConsolePrinter.printInfo("Thank you for using FASTag Toll Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Please enter a number between 1 and 5.");
            }
        }

        scanner.close();
    }

    // Simple helper method to handle toll payment input from the user
    private static void processTollPayment(Scanner scanner, TollService tollService) {
        String regNumber = ConsolePrinter.promptVehicleRegistration(scanner, "PROCESS TOLL PAYMENT");
        System.out.print("Is it peak hour? (yes/no): ");
        String peakInput = scanner.nextLine().trim();
        boolean isPeakHour = peakInput.equalsIgnoreCase("yes") || peakInput.equalsIgnoreCase("y");

        try {
            Transaction txn = tollService.processToll(regNumber, isPeakHour);
            ConsolePrinter.printSuccess("Toll paid successfully! Transaction ID: " + txn.transactionId);
        } catch (Exception e) {
            ConsolePrinter.printError("Toll payment failed: " + e.getMessage());
        }
    }
}
