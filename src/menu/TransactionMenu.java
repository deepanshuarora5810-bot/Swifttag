package menu;

import model.Transaction;
import service.TransactionService;
import util.ConsolePrinter;

import java.util.List;
import java.util.Scanner;

/**
 * Menu handler for querying transaction logs and payment statements.
 */
public class TransactionMenu {

    private final TransactionService transactionService;
    private final Scanner scanner;

    public TransactionMenu(Scanner scanner) {
        this.scanner = scanner;
        this.transactionService = new TransactionService();
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printHeader("TRANSACTION HISTORY & AUDIT LOGS");
            System.out.println("1. View All Transactions");
            System.out.println("2. View Toll Deductions Only");
            System.out.println("3. View Wallet Recharge History Only");
            System.out.println("4. Search Transactions by Vehicle Registration");
            System.out.println("5. Search Transactions by FASTag ID");
            System.out.println("6. Return to Previous Menu");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    displayTransactions(transactionService.getAllTransactions(), "ALL SYSTEM TRANSACTIONS");
                    break;
                case "2":
                    displayTransactions(transactionService.getTollTransactions(), "TOLL DEDUCTION TRANSACTIONS");
                    break;
                case "3":
                    displayTransactions(transactionService.getRechargeTransactions(), "WALLET RECHARGE TRANSACTIONS");
                    break;
                case "4":
                    searchByVehicle();
                    break;
                case "5":
                    searchByFastag();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid choice! Select between 1 and 6.");
            }
        }
    }

    private void displayTransactions(List<Transaction> list, String title) {
        ConsolePrinter.printSubHeader(title + " (" + list.size() + " records)");
        transactionService.displayTransactionTable(list);
    }

    private void searchByVehicle() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "SEARCH TRANSACTIONS BY VEHICLE");
        List<Transaction> list = transactionService.getTransactionsByVehicle(reg);
        displayTransactions(list, "Transactions for Vehicle: " + reg.toUpperCase());
    }

    private void searchByFastag() {
        String id = ConsolePrinter.promptFastagId(scanner, "SEARCH TRANSACTIONS BY FASTAG ID");
        List<Transaction> list = transactionService.getTransactionsByFastag(id);
        displayTransactions(list, "Transactions for FASTag ID: " + id.toUpperCase());
    }
}
