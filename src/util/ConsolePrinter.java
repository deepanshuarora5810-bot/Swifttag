package util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.FastagAccount;
import model.Vehicle;
import repository.BlacklistRepository;
import repository.FastagRepository;
import repository.VehicleRepository;

/**
 * Utility class for formatting console outputs, tables, receipts, and menus.
 */
public final class ConsolePrinter {

    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BOLD = "\u001B[1m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_CYAN = "\u001B[36m";

    private ConsolePrinter() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("=".repeat(65));
        System.out.printf("   %s%s%s%n", ANSI_BOLD + ANSI_CYAN, title.toUpperCase(), ANSI_RESET);
        System.out.println("=".repeat(65));
    }

    public static void printSubHeader(String title) {
        System.out.println("-".repeat(65));
        System.out.printf("   %s%s%s%n", ANSI_BOLD, title, ANSI_RESET);
        System.out.println("-".repeat(65));
    }

    public static void printSuccess(String message) {
        System.out.printf("%s[SUCCESS] %s%s%n", ANSI_GREEN, message, ANSI_RESET);
    }

    public static void printError(String message) {
        System.out.printf("%s[ERROR] %s%s%n", ANSI_RED, message, ANSI_RESET);
    }

    public static void printWarning(String message) {
        System.out.printf("%s[WARNING] %s%s%n", ANSI_YELLOW, message, ANSI_RESET);
    }

    public static void printInfo(String message) {
        System.out.printf("%s[INFO] %s%s%n", ANSI_BLUE, message, ANSI_RESET);
    }

    public static void printDivider() {
        System.out.println("-".repeat(65));
    }

    public static void printTollReceipt(String txnId, String regNumber, String vehicleType,
                                        String ownerName, BigDecimal tollAmount,
                                        BigDecimal remainingBalance, String plazaName) {
        System.out.println();
        System.out.println("+" + "=".repeat(60) + "+");
        System.out.printf("|%s%n", centerString("NATIONAL HIGHWAYS AUTHORITY OF INDIA", 60));
        System.out.printf("|%s%n", centerString("FASTag ELECTRONIC TOLL RECEIPT", 60));
        System.out.println("+" + "-".repeat(60) + "+");
        System.out.printf("| %-22s: %-35s|%n", "Receipt / Txn ID", txnId);
        System.out.printf("| %-22s: %-35s|%n", "Date & Time", DateTimeUtil.getCurrentFormattedDateTime());
        System.out.printf("| %-22s: %-35s|%n", "Toll Plaza", plazaName);
        System.out.printf("| %-22s: %-35s|%n", "Vehicle Number", regNumber);
        System.out.printf("| %-22s: %-35s|%n", "Vehicle Type", vehicleType);
        System.out.printf("| %-22s: %-35s|%n", "Owner Name", ownerName);
        System.out.println("+" + "-".repeat(60) + "+");
        System.out.printf("| %-22s: ₹%-34.2f|%n", "Toll Fee Deducted", tollAmount);
        System.out.printf("| %-22s: ₹%-34.2f|%n", "Remaining Balance", remainingBalance);
        System.out.printf("| %-22s: %-35s|%n", "Payment Mode", "FASTag RFID Auto-Debit");
        System.out.printf("| %-22s: %-35s|%n", "Payment Status", "SUCCESS");
        System.out.println("+" + "=".repeat(60) + "+");
        System.out.printf("|%s%n", centerString("Have a Safe & Smooth Journey!", 60));
        System.out.println("+" + "=".repeat(60) + "+");
        System.out.println();
    }

    public static void printRechargeReceipt(String txnId, String fastagId, String regNumber,
                                           BigDecimal rechargeAmount, BigDecimal newBalance) {
        System.out.println();
        System.out.println("+" + "=".repeat(56) + "+");
        System.out.printf("|%s%n", centerString("FASTag WALLET RECHARGE RECEIPT", 56));
        System.out.println("+" + "-".repeat(56) + "+");
        System.out.printf("| %-20s: %-31s|%n", "Transaction ID", txnId);
        System.out.printf("| %-20s: %-31s|%n", "FASTag ID", fastagId);
        System.out.printf("| %-20s: %-31s|%n", "Vehicle Reg No", regNumber);
        System.out.printf("| %-20s: %-31s|%n", "Date & Time", DateTimeUtil.getCurrentFormattedDateTime());
        System.out.printf("| %-20s: ₹%-30.2f|%n", "Recharge Amount", rechargeAmount);
        System.out.printf("| %-20s: ₹%-30.2f|%n", "Updated Balance", newBalance);
        System.out.printf("| %-20s: %-31s|%n", "Status", "SUCCESS");
        System.out.println("+" + "=".repeat(56) + "+");
        System.out.println();
    }

    public static String promptVehicleRegistration(Scanner scanner, String title) {
        printSubHeader(title != null ? title : "SELECT VEHICLE");
        List<Vehicle> vehicles = new VehicleRepository().findAll();
        if (vehicles.isEmpty()) {
            System.out.print("Enter Vehicle Registration Number: ");
            return scanner.nextLine().trim();
        }

        System.out.println("Available Registered Vehicles:");
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            System.out.printf("  [%d] %-12s | %-6s | Owner: %-18s | Mobile: %s%n",
                    (i + 1),
                    v.registrationNumber,
                    v.vehicleType,
                    v.owner != null ? v.owner.name : "N/A",
                    v.owner != null ? v.owner.mobileNumber : "N/A");
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Enter Choice (1-%d) or type custom vehicle number: ", vehicles.size());
        String input = scanner.nextLine().trim();

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= vehicles.size()) {
                String selected = vehicles.get(choice - 1).registrationNumber;
                System.out.println("-> Selected: " + selected);
                return selected;
            }
        } catch (NumberFormatException ignored) {
        }
        return input;
    }

    public static String promptBlacklistedVehicle(Scanner scanner, String title) {
        printSubHeader(title != null ? title : "SELECT BLACKLISTED VEHICLE");
        BlacklistRepository blacklistRepo = new BlacklistRepository();
        java.util.Map<String, String> blacklistMap = blacklistRepo.getAllWithReasons();
        if (blacklistMap.isEmpty()) {
            System.out.print("Enter Vehicle Registration Number: ");
            return scanner.nextLine().trim();
        }

        List<String> list = new ArrayList<>(blacklistMap.keySet());
        System.out.println("Currently Blacklisted Vehicles:");
        for (int i = 0; i < list.size(); i++) {
            String reg = list.get(i);
            String reason = blacklistMap.getOrDefault(reg, "Administrative Block");
            System.out.printf("  [%d] %-14s | Reason: %s%n", (i + 1), reg, reason);
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Enter Choice (1-%d) or type vehicle number: ", list.size());
        String input = scanner.nextLine().trim();

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= list.size()) {
                String selected = list.get(choice - 1);
                System.out.println("-> Selected: " + selected);
                return selected;
            }
        } catch (NumberFormatException ignored) {
        }
        return input;
    }

    public static String promptFastagId(Scanner scanner, String title) {
        printSubHeader(title != null ? title : "SELECT FASTAG ACCOUNT");
        List<FastagAccount> accounts = new FastagRepository().findAll();
        if (accounts.isEmpty()) {
            System.out.print("Enter FASTag ID: ");
            return scanner.nextLine().trim();
        }

        System.out.println("Available FASTag Accounts:");
        for (int i = 0; i < accounts.size(); i++) {
            FastagAccount acc = accounts.get(i);
            System.out.printf("  [%d] %-12s | Vehicle: %-12s | Balance: ₹%-8.2f | Status: %s%n",
                    (i + 1),
                    acc.fastagId,
                    acc.vehicleRegNumber,
                    acc.balance,
                    acc.status);
        }
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("Enter Choice (1-%d) or type FASTag ID: ", accounts.size());
        String input = scanner.nextLine().trim();

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= accounts.size()) {
                String selected = accounts.get(choice - 1).fastagId;
                System.out.println("-> Selected: " + selected);
                return selected;
            }
        } catch (NumberFormatException ignored) {
        }
        return input;
    }

    private static String centerString(String text, int width) {
        if (text == null) text = "";
        if (text.length() >= width) return text.substring(0, width);
        int totalPad = width - text.length();
        int leftPad = totalPad / 2;
        int rightPad = totalPad - leftPad;
        return " ".repeat(leftPad) + text + " ".repeat(rightPad) + "|";
    }
}
