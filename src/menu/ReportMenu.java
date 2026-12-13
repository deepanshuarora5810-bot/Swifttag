package menu;

import service.ReportService;
import util.ConsolePrinter;

import java.util.Scanner;

/**
 * Menu handler for viewing reports and audit metrics.
 */
public class ReportMenu {

    private final ReportService reportService;
    private final Scanner scanner;

    public ReportMenu(Scanner scanner) {
        this.scanner = scanner;
        this.reportService = new ReportService();
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printHeader("REPORTS & REVENUE ANALYTICS");
            System.out.println("1. Executive Summary & Toll Metrics");
            System.out.println("2. Vehicle-wise Journey & Toll Audit");
            System.out.println("3. Daily Toll Revenue Report (Today)");
            System.out.println("4. FASTag Wallet Balance & Health Report");
            System.out.println("5. Return to Previous Menu");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-5): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    reportService.generateExecutiveSummary();
                    break;
                case "2":
                    String reg = ConsolePrinter.promptVehicleRegistration(scanner, "SELECT VEHICLE FOR AUDIT REPORT");
                    reportService.generateVehicleWiseReport(reg);
                    break;
                case "3":
                    reportService.generateDailyTollReport();
                    break;
                case "4":
                    reportService.generateWalletBalanceReport();
                    break;
                case "5":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Select between 1 and 5.");
            }
        }
    }
}
