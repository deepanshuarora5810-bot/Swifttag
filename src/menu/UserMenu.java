package menu;

import model.FastagAccount;
import model.Transaction;
import model.Vehicle;
import service.FastagService;
import service.TransactionService;
import service.VehicleService;
import util.ConsolePrinter;

import java.util.List;
import java.util.Scanner;

/**
 * Menu handler for Vehicle Owner / Public User self-service portal.
 */
public class UserMenu {

    private final VehicleService vehicleService;
    private final FastagService fastagService;
    private final TransactionService transactionService;
    private final Scanner scanner;

    public UserMenu(Scanner scanner) {
        this.scanner = scanner;
        this.vehicleService = new VehicleService();
        this.fastagService = new FastagService();
        this.transactionService = new TransactionService();
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printHeader("VEHICLE OWNER / USER PORTAL");
            System.out.println("1. Check My FASTag Balance");
            System.out.println("2. View My Vehicle Details");
            System.out.println("3. View My Toll & Recharge Statement");
            System.out.println("4. Return to Main Menu");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    checkBalance();
                    break;
                case "2":
                    viewVehicle();
                    break;
                case "3":
                    viewStatement();
                    break;
                case "4":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Please enter a choice between 1 and 4.");
            }
        }
    }

    private void checkBalance() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "CHECK FASTAG BALANCE");
        try {
            FastagAccount account = fastagService.getAccountByVehicle(reg);
            ConsolePrinter.printSuccess("FASTag ID: " + account.fastagId +
                    " | Vehicle: " + account.vehicleRegNumber +
                    " | Balance: ₹" + account.balance +
                    " | Status: " + account.status);
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    private void viewVehicle() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "VIEW VEHICLE DETAILS");
        try {
            Vehicle vehicle = vehicleService.findVehicle(reg);
            System.out.println();
            System.out.println("Vehicle Details:");
            System.out.println("  ID             : " + vehicle.vehicleId);
            System.out.println("  Registration   : " + vehicle.registrationNumber);
            System.out.println("  Type           : " + vehicle.vehicleType);
            System.out.println("  Owner Name     : " + vehicle.owner.name);
            System.out.println("  Owner Mobile   : " + vehicle.owner.mobileNumber);
            System.out.println("  Applicable Toll: ₹" + vehicle.calculateToll());
            System.out.println();
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    private void viewStatement() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "VIEW ACCOUNT STATEMENT");
        List<Transaction> txns = transactionService.getTransactionsByVehicle(reg);
        transactionService.displayTransactionTable(txns);
    }
}
