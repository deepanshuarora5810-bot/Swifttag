package service;

import model.FastagAccount;
import model.Transaction;
import model.Vehicle;
import repository.BlacklistRepository;
import repository.FastagRepository;
import repository.TransactionRepository;
import repository.VehicleRepository;
import util.ConsolePrinter;
import util.DateTimeUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service for generating comprehensive audit, financial, and analytical reports.
 */
public class ReportService {

    private final VehicleRepository vehicleRepository;
    private final FastagRepository fastagRepository;
    private final TransactionRepository transactionRepository;
    private final BlacklistRepository blacklistRepository;

    public ReportService() {
        this.vehicleRepository = new VehicleRepository();
        this.fastagRepository = new FastagRepository();
        this.transactionRepository = new TransactionRepository();
        this.blacklistRepository = new BlacklistRepository();
    }

    public void generateExecutiveSummary() {
        ConsolePrinter.printHeader("EXECUTIVE SUMMARY & SYSTEM METRICS");

        int totalVehicles = vehicleRepository.count();
        int totalFastags = fastagRepository.count();
        int totalBlacklisted = blacklistRepository.count();

        List<Transaction> allTxns = transactionRepository.findAll();
        BigDecimal totalTollCollected = BigDecimal.ZERO;
        BigDecimal totalRecharged = BigDecimal.ZERO;
        int tollTxnCount = 0;
        int rechargeTxnCount = 0;

        for (Transaction t : allTxns) {
            if (Transaction.TYPE_TOLL_PAYMENT.equalsIgnoreCase(t.transactionType)) {
                totalTollCollected = totalTollCollected.add(t.amount);
                tollTxnCount++;
            } else if (Transaction.TYPE_RECHARGE.equalsIgnoreCase(t.transactionType)) {
                totalRecharged = totalRecharged.add(t.amount);
                rechargeTxnCount++;
            }
        }

        System.out.println("+" + "-".repeat(50) + "+");
        System.out.printf("| %-30s: %-15d|%n", "Total Registered Vehicles", totalVehicles);
        System.out.printf("| %-30s: %-15d|%n", "Total Active FASTag Accounts", totalFastags);
        System.out.printf("| %-30s: %-15d|%n", "Total Blacklisted Vehicles", totalBlacklisted);
        System.out.println("+" + "-".repeat(50) + "+");
        System.out.printf("| %-30s: %-15d|%n", "Total Toll Transactions", tollTxnCount);
        System.out.printf("| %-30s: ₹%-14.2f|%n", "Total Toll Revenue Collected", totalTollCollected);
        System.out.println("+" + "-".repeat(50) + "+");
        System.out.printf("| %-30s: %-15d|%n", "Total Wallet Top-ups", rechargeTxnCount);
        System.out.printf("| %-30s: ₹%-14.2f|%n", "Total Wallet Funds Recharged", totalRecharged);
        System.out.println("+" + "-".repeat(50) + "+");
        System.out.println();
    }

    public void generateVehicleWiseReport(String regNumber) {
        String clean = "";
        if (regNumber != null) {
            clean = regNumber.toUpperCase().trim();
        }
        ConsolePrinter.printSubHeader("Vehicle Audit Report: " + clean);

        Vehicle vehicle = vehicleRepository.findByRegistrationNumber(clean);
        if (vehicle == null) {
            ConsolePrinter.printError("Vehicle " + clean + " not found in registry.");
            return;
        }

        FastagAccount fastag = fastagRepository.findByVehicleRegNumber(clean);
        boolean isBlacklisted = blacklistRepository.isBlacklisted(clean);
        List<Transaction> txns = transactionRepository.findByVehicleRegNumber(clean);

        String fastagIdText = "NONE";
        String balanceText = "0.00";
        String statusText = "N/A";
        if (fastag != null) {
            fastagIdText = fastag.fastagId;
            balanceText = fastag.balance.toString();
            statusText = fastag.status;
        }

        String blacklistText = "NO (Clean)";
        if (isBlacklisted) {
            blacklistText = "YES - " + blacklistRepository.getReason(clean);
        }

        System.out.printf("Owner Name        : %s%n", vehicle.owner.name);
        System.out.printf("Contact Number    : %s%n", vehicle.owner.mobileNumber);
        System.out.printf("Vehicle Type      : %s%n", vehicle.vehicleType);
        System.out.printf("Standard Toll Fee : ₹%.2f%n", vehicle.calculateToll());
        System.out.printf("FASTag Account ID : %s%n", fastagIdText);
        System.out.printf("Current Balance   : ₹%s%n", balanceText);
        System.out.printf("FASTag Status     : %s%n", statusText);
        System.out.printf("Blacklist Status  : %s%n", blacklistText);
        System.out.printf("Total Journeys    : %d%n", txns.size());

        BigDecimal totalSpent = BigDecimal.ZERO;
        for (Transaction t : txns) {
            if (Transaction.TYPE_TOLL_PAYMENT.equalsIgnoreCase(t.transactionType)) {
                totalSpent = totalSpent.add(t.amount);
            }
        }
        System.out.printf("Total Toll Spent  : ₹%.2f%n", totalSpent);
        System.out.println();
    }

    public void generateDailyTollReport() {
        ConsolePrinter.printSubHeader("Daily Toll Revenue Report (Today: " + LocalDate.now() + ")");

        List<Transaction> allTxns = transactionRepository.findAll();
        LocalDate today = LocalDate.now();

        BigDecimal dayTotal = BigDecimal.ZERO;
        int count = 0;

        System.out.println("+" + "-".repeat(85) + "+");
        System.out.printf("| %-22s | %-12s | %-12s | %-12s | %-15s |%n",
                "Transaction ID", "Vehicle Reg", "Plaza", "Amount", "Time");
        System.out.println("+" + "-".repeat(85) + "+");

        for (Transaction t : allTxns) {
            if (Transaction.TYPE_TOLL_PAYMENT.equalsIgnoreCase(t.transactionType)
                    && t.timestamp.toLocalDate().equals(today)) {
                dayTotal = dayTotal.add(t.amount);
                count++;
                System.out.printf("| %-22s | %-12s | %-12s | ₹%-11.2f | %-15s |%n",
                        t.transactionId,
                        t.vehicleRegNumber,
                        t.tollPlazaId,
                        t.amount,
                        DateTimeUtil.formatTime(t.timestamp));
            }
        }
        System.out.println("+" + "-".repeat(85) + "+");
        System.out.printf("Total Tolls Processed Today: %d | Total Revenue Today: ₹%.2f%n", count, dayTotal);
        System.out.println();
    }

    public void generateWalletBalanceReport() {
        ConsolePrinter.printSubHeader("FASTag Wallet Balance & Health Report");
        List<FastagAccount> accounts = fastagRepository.findAll();

        if (accounts.isEmpty()) {
            ConsolePrinter.printInfo("No FASTag accounts found.");
            return;
        }

        System.out.println("+" + "-".repeat(70) + "+");
        System.out.printf("| %-15s | %-15s | %-15s | %-14s |%n", "FASTag ID", "Vehicle Reg", "Balance", "Status");
        System.out.println("+" + "-".repeat(70) + "+");

        BigDecimal totalWalletPool = BigDecimal.ZERO;
        int lowBalanceCount = 0;

        for (FastagAccount acc : accounts) {
            totalWalletPool = totalWalletPool.add(acc.balance);
            boolean isLow = acc.balance.compareTo(new BigDecimal("100.00")) < 0;
            String displayStatus = acc.status;
            if (isLow) {
                lowBalanceCount++;
                displayStatus = acc.status + " (LOW)";
            }

            System.out.printf("| %-15s | %-15s | ₹%-14.2f | %-14s |%n",
                    acc.fastagId,
                    acc.vehicleRegNumber,
                    acc.balance,
                    displayStatus);
        }
        System.out.println("+" + "-".repeat(70) + "+");
        System.out.printf("Total Accounts: %d | Total Pooled Funds: ₹%.2f | Low Balance Accounts: %d%n",
                accounts.size(), totalWalletPool, lowBalanceCount);
        System.out.println();
    }
}
