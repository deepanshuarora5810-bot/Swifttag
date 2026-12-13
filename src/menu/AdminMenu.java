package menu;

import model.Transaction;
import service.AdminService;
import service.BlacklistService;
import service.TollService;
import util.ConsolePrinter;

import java.util.Map;
import java.util.Scanner;

/**
 * Menu handler for Admin operations, authentication, and system control.
 */
public class AdminMenu {

    private final AdminService adminService;
    private final BlacklistService blacklistService;
    private final TollService tollService;
    private final VehicleMenu vehicleMenu;
    private final FastagMenu fastagMenu;
    private final TransactionMenu transactionMenu;
    private final ReportMenu reportMenu;
    private final Scanner scanner;

    public AdminMenu(Scanner scanner) {
        this.scanner = scanner;
        this.adminService = new AdminService();
        this.blacklistService = new BlacklistService();
        this.tollService = new TollService();
        this.vehicleMenu = new VehicleMenu(scanner);
        this.fastagMenu = new FastagMenu(scanner);
        this.transactionMenu = new TransactionMenu(scanner);
        this.reportMenu = new ReportMenu(scanner);
    }

    public void showLoginMenu() {
        ConsolePrinter.printHeader("ADMINISTRATOR AUTHENTICATION");
        System.out.println("Default Demo Credentials: Username: admin | Password: admin123");
        ConsolePrinter.printDivider();

        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine().trim();

        if (adminService.login(username, password)) {
            ConsolePrinter.printSuccess("Welcome, " + adminService.getCurrentLoggedInAdmin().fullName + "!");
            showAdminDashboard();
        } else {
            ConsolePrinter.printError("Invalid Admin Username or Password! Access Denied.");
        }
    }

    public void showAdminDashboard() {
        boolean exitAdmin = false;
        while (!exitAdmin) {
            ConsolePrinter.printHeader("ADMINISTRATOR CONTROL DASHBOARD");
            System.out.println("1. Register Vehicle");
            System.out.println("2. Create FASTag Account");
            System.out.println("3. Recharge FASTag Wallet");
            System.out.println("4. Process Toll Payment");
            System.out.println("5. View & Manage Vehicles");
            System.out.println("6. View & Manage FASTag Accounts");
            System.out.println("7. Transaction History");
            System.out.println("8. Blacklist Management");
            System.out.println("9. Generate Reports");
            System.out.println("10. Logout");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-10): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    vehicleMenu.registerVehicle();
                    break;
                case "2":
                    fastagMenu.createAccount();
                    break;
                case "3":
                    fastagMenu.rechargeWallet();
                    break;
                case "4":
                    processTollPayment();
                    break;
                case "5":
                    vehicleMenu.showMenu();
                    break;
                case "6":
                    fastagMenu.showMenu();
                    break;
                case "7":
                    transactionMenu.showMenu();
                    break;
                case "8":
                    manageBlacklist();
                    break;
                case "9":
                    reportMenu.showMenu();
                    break;
                case "10":
                    adminService.logout();
                    ConsolePrinter.printInfo("Admin logged out successfully.");
                    exitAdmin = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Please enter a number between 1 and 10.");
            }
        }
    }

    private void processTollPayment() {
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

    public void manageBlacklist() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printSubHeader("BLACKLIST MANAGEMENT");
            System.out.println("1. Blacklist a Vehicle");
            System.out.println("2. Remove Vehicle from Blacklist");
            System.out.println("3. View All Blacklisted Vehicles");
            System.out.println("4. Check Vehicle Blacklist Status");
            System.out.println("5. Return to Previous Menu");
            System.out.print("Select an option (1-5): ");

            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    String reg = ConsolePrinter.promptVehicleRegistration(scanner, "SELECT VEHICLE TO BLACKLIST");
                    System.out.print("Enter Reason for Blacklisting: ");
                    String reason = scanner.nextLine().trim();
                    try {
                        blacklistService.addToBlacklist(reg, reason);
                        ConsolePrinter.printSuccess("Vehicle " + reg.toUpperCase() + " has been BLACKLISTED.");
                    } catch (Exception e) {
                        ConsolePrinter.printError(e.getMessage());
                    }
                    break;
                case "2":
                    String unblockReg = ConsolePrinter.promptBlacklistedVehicle(scanner, "SELECT VEHICLE TO UNBLOCK");
                    if (blacklistService.removeFromBlacklist(unblockReg)) {
                        ConsolePrinter.printSuccess("Vehicle " + unblockReg.toUpperCase() + " removed from Blacklist.");
                    } else {
                        ConsolePrinter.printWarning("Vehicle " + unblockReg.toUpperCase() + " was not in Blacklist.");
                    }
                    break;
                case "3":
                    Map<String, String> map = blacklistService.getAllWithReasons();
                    if (map.isEmpty()) {
                        ConsolePrinter.printInfo("No vehicles are currently blacklisted.");
                    } else {
                        System.out.println("+" + "-".repeat(60) + "+");
                        System.out.printf("| %-18s | %-37s |%n", "Vehicle Number", "Reason");
                        System.out.println("+" + "-".repeat(60) + "+");
                        for (Map.Entry<String, String> entry : map.entrySet()) {
                            System.out.printf("| %-18s | %-37s |%n", entry.getKey(), entry.getValue());
                        }
                        System.out.println("+" + "-".repeat(60) + "+");
                    }
                    break;
                case "4":
                    String checkReg = ConsolePrinter.promptVehicleRegistration(scanner, "CHECK BLACKLIST STATUS");
                    if (blacklistService.isBlacklisted(checkReg)) {
                        ConsolePrinter.printWarning("Vehicle " + checkReg.toUpperCase() + " is BLACKLISTED! Reason: " + blacklistService.getBlacklistReason(checkReg));
                    } else {
                        ConsolePrinter.printSuccess("Vehicle " + checkReg.toUpperCase() + " is NOT blacklisted (Clean).");
                    }
                    break;
                case "5":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid selection!");
            }
        }
    }
}
