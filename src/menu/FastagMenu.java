package menu;

import model.FastagAccount;
import model.Transaction;
import service.FastagService;
import service.RechargeService;
import util.ConsolePrinter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Menu handler for FASTag account management and wallet recharges.
 */
public class FastagMenu {

    private final Scanner scanner;
    private final FastagService fastagService;
    private final RechargeService rechargeService;

    public FastagMenu(Scanner scanner) {
        this.scanner = scanner;
        this.fastagService = new FastagService();
        this.rechargeService = new RechargeService();
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printHeader("FASTAG ACCOUNT MANAGEMENT");
            System.out.println("1. Create FASTag Account");
            System.out.println("2. View FASTag by Vehicle Number");
            System.out.println("3. View FASTag by FASTag ID");
            System.out.println("4. Recharge FASTag Wallet");
            System.out.println("5. Change FASTag Status");
            System.out.println("6. List All FASTag Accounts");
            System.out.println("7. Return to Previous Menu");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-7): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    createAccount();
                    break;
                case "2":
                    viewByVehicle();
                    break;
                case "3":
                    viewById();
                    break;
                case "4":
                    rechargeWallet();
                    break;
                case "5":
                    changeStatus();
                    break;
                case "6":
                    listAll();
                    break;
                case "7":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Please enter a number between 1 and 7.");
            }
        }
    }

    public void createAccount() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "CREATE FASTAG ACCOUNT");
        System.out.print("Enter Initial Deposit Amount (₹): ");
        String amtStr = scanner.nextLine().trim();
        try {
            BigDecimal amount = BigDecimal.ZERO;
            if (!amtStr.isEmpty()) {
                amount = new BigDecimal(amtStr);
            }
            FastagAccount acc = fastagService.createAccount(reg, amount);
            ConsolePrinter.printSuccess("Created FASTag: " + acc);
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    private void viewByVehicle() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "VIEW FASTAG BY VEHICLE");
        try {
            FastagAccount acc = fastagService.getAccountByVehicle(reg);
            System.out.println(acc);
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    private void viewById() {
        System.out.print("Enter FASTag ID (e.g. FTAG-5001): ");
        String id = scanner.nextLine().trim();
        try {
            FastagAccount acc = fastagService.getAccountById(id);
            System.out.println(acc);
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    public void rechargeWallet() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "RECHARGE FASTAG WALLET");
        System.out.print("Enter Recharge Amount (₹): ");
        try {
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
            Transaction txn = rechargeService.rechargeWallet(reg, amount);
            ConsolePrinter.printSuccess("Wallet recharged! New Balance: ₹" + txn.balanceAfter);
        } catch (Exception e) {
            ConsolePrinter.printError("Recharge failed: " + e.getMessage());
        }
    }

    private void changeStatus() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "CHANGE FASTAG STATUS");
        try {
            FastagAccount acc = fastagService.getAccountByVehicle(reg);
            System.out.println("Current status: " + acc.status);
            System.out.print("Enter new status (ACTIVE / INACTIVE / BLOCKED): ");
            String newStatus = scanner.nextLine().trim().toUpperCase();
            fastagService.updateAccountStatus(reg, newStatus);
            ConsolePrinter.printSuccess("Status updated to " + newStatus);
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    private void listAll() {
        List<FastagAccount> accounts = fastagService.getAllAccounts();
        if (accounts.isEmpty()) {
            ConsolePrinter.printInfo("No FASTag accounts found.");
            return;
        }
        for (FastagAccount acc : accounts) {
            System.out.println(acc);
        }
    }
}
