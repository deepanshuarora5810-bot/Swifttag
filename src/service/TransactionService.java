package service;

import model.Transaction;
import repository.TransactionRepository;
import util.ConsolePrinter;
import util.DateTimeUtil;
import util.InputValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Service managing transaction logs, filtering, and reporting.
 */
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService() {
        this.transactionRepository = new TransactionRepository();
    }

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTollTransactions() {
        List<Transaction> tollList = new ArrayList<>();
        for (Transaction t : transactionRepository.findAll()) {
            if (Transaction.TYPE_TOLL_PAYMENT.equalsIgnoreCase(t.transactionType)) {
                tollList.add(t);
            }
        }
        return tollList;
    }

    public List<Transaction> getRechargeTransactions() {
        List<Transaction> rechargeList = new ArrayList<>();
        for (Transaction t : transactionRepository.findAll()) {
            if (Transaction.TYPE_RECHARGE.equalsIgnoreCase(t.transactionType)) {
                rechargeList.add(t);
            }
        }
        return rechargeList;
    }

    public List<Transaction> getTransactionsByVehicle(String regNumber) {
        String clean = InputValidator.cleanRegistrationNumber(regNumber);
        return transactionRepository.findByVehicleRegNumber(clean);
    }

    public List<Transaction> getTransactionsByFastag(String fastagId) {
        if (!InputValidator.isNotBlank(fastagId)) {
            return new ArrayList<>();
        }
        return transactionRepository.findByFastagId(fastagId.trim().toUpperCase());
    }

    public void displayTransactionTable(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            ConsolePrinter.printInfo("No transactions recorded yet.");
            return;
        }

        System.out.println("+" + "-".repeat(110) + "+");
        System.out.printf("| %-22s | %-12s | %-12s | %-14s | %-10s | %-10s | %-16s |%n",
                "Transaction ID", "FASTag ID", "Vehicle Reg", "Type", "Amount", "Balance", "Date & Time");
        System.out.println("+" + "-".repeat(110) + "+");

        for (Transaction t : transactions) {
            System.out.printf("| %-22s | %-12s | %-12s | %-14s | ₹%-9.2f | ₹%-9.2f | %-16s |%n",
                    t.transactionId,
                    t.fastagId,
                    t.vehicleRegNumber,
                    t.transactionType,
                    t.amount,
                    t.balanceAfter,
                    DateTimeUtil.formatDateTime(t.timestamp));
        }
        System.out.println("+" + "-".repeat(110) + "+");
    }
}
