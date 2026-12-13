package menu;

import exception.DuplicateVehicleException;
import exception.VehicleNotFoundException;
import model.Vehicle;
import service.VehicleService;
import util.ConsolePrinter;
import util.DateTimeUtil;

import java.util.List;
import java.util.Scanner;

/**
 * Menu handler for Vehicle Registration and Management operations.
 */
public class VehicleMenu {

    private final VehicleService vehicleService;
    private final Scanner scanner;

    public VehicleMenu(Scanner scanner) {
        this.scanner = scanner;
        this.vehicleService = new VehicleService();
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            ConsolePrinter.printHeader("VEHICLE MANAGEMENT SYSTEM");
            System.out.println("1. Register New Vehicle");
            System.out.println("2. Search Vehicle by Registration Number");
            System.out.println("3. Update Owner Contact Details");
            System.out.println("4. Delete Vehicle Record");
            System.out.println("5. Display All Registered Vehicles");
            System.out.println("6. Return to Previous Menu");
            ConsolePrinter.printDivider();
            System.out.print("Select an option (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    registerVehicle();
                    break;
                case "2":
                    searchVehicle();
                    break;
                case "3":
                    updateContact();
                    break;
                case "4":
                    deleteVehicle();
                    break;
                case "5":
                    displayAllVehicles();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    ConsolePrinter.printError("Invalid option! Please enter a choice between 1 and 6.");
            }
        }
    }

    public void registerVehicle() {
        ConsolePrinter.printSubHeader("REGISTER NEW VEHICLE");
        try {
            System.out.print("Enter Vehicle Registration Number (e.g. DL01AB1234): ");
            String regNumber = scanner.nextLine().trim();

            System.out.println("Select Vehicle Type:");
            System.out.println("  1. Car   (Toll: ₹100)");
            System.out.println("  2. Bike  (Toll: ₹50)");
            System.out.println("  3. Bus   (Toll: ₹200)");
            System.out.println("  4. Truck (Toll: ₹250)");
            System.out.print("Choice (1-4): ");
            String typeChoice = scanner.nextLine().trim();

            String vehicleType;
            switch (typeChoice) {
                case "1": vehicleType = "Car"; break;
                case "2": vehicleType = "Bike"; break;
                case "3": vehicleType = "Bus"; break;
                case "4": vehicleType = "Truck"; break;
                default:
                    ConsolePrinter.printError("Invalid type selection! Registration aborted.");
                    return;
            }

            System.out.print("Enter Owner Full Name: ");
            String ownerName = scanner.nextLine().trim();

            System.out.print("Enter 10-Digit Mobile Number: ");
            String mobileNumber = scanner.nextLine().trim();

            System.out.print("Enter Owner Email (optional, press Enter to skip): ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) email = "N/A";

            System.out.print("Enter Owner Address (optional, press Enter to skip): ");
            String address = scanner.nextLine().trim();
            if (address.isEmpty()) address = "N/A";

            Vehicle registered = vehicleService.registerVehicle(regNumber, vehicleType, ownerName, mobileNumber, email, address);
            ConsolePrinter.printSuccess("Vehicle Registered Successfully!");
            System.out.println("Generated Vehicle ID : " + registered.vehicleId);
            System.out.println("Registration Number  : " + registered.registrationNumber);
            System.out.println("Category             : " + registered.vehicleType);
            System.out.println("Standard Toll Fee    : ₹" + registered.calculateToll());

        } catch (DuplicateVehicleException | IllegalArgumentException e) {
            ConsolePrinter.printError(e.getMessage());
        } catch (Exception e) {
            ConsolePrinter.printError("Unexpected error during vehicle registration: " + e.getMessage());
        }
    }

    public void searchVehicle() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "SEARCH VEHICLE DETAILS");
        try {
            Vehicle vehicle = vehicleService.findVehicle(reg);
            ConsolePrinter.printSubHeader("VEHICLE DETAILS FOUND");
            System.out.printf("  Vehicle ID          : %s%n", vehicle.vehicleId);
            System.out.printf("  Registration Number : %s%n", vehicle.registrationNumber);
            System.out.printf("  Vehicle Category    : %s%n", vehicle.vehicleType);
            System.out.printf("  Owner Name          : %s%n", vehicle.owner.name);
            System.out.printf("  Contact Mobile      : %s%n", vehicle.owner.mobileNumber);
            System.out.printf("  Owner Email         : %s%n", vehicle.owner.email);
            System.out.printf("  Owner Address       : %s%n", vehicle.owner.address);
            System.out.printf("  Standard Toll       : ₹%s%n", vehicle.calculateToll());
            System.out.printf("  Registration Date   : %s%n", DateTimeUtil.formatDateTime(vehicle.registrationDate));
        } catch (VehicleNotFoundException e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    public void updateContact() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "UPDATE OWNER CONTACT DETAILS");
        try {
            System.out.print("Enter New 10-Digit Mobile Number: ");
            String newMobile = scanner.nextLine().trim();
            System.out.print("Enter New Email: ");
            String newEmail = scanner.nextLine().trim();

            vehicleService.updateOwnerContact(reg, newMobile, newEmail);
            ConsolePrinter.printSuccess("Owner contact details updated successfully.");
        } catch (Exception e) {
            ConsolePrinter.printError(e.getMessage());
        }
    }

    public void deleteVehicle() {
        String reg = ConsolePrinter.promptVehicleRegistration(scanner, "DELETE VEHICLE RECORD");
        System.out.print("Are you sure you want to delete vehicle " + reg.toUpperCase() + "? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(confirm) || "yes".equalsIgnoreCase(confirm)) {
            try {
                vehicleService.deleteVehicle(reg);
                ConsolePrinter.printSuccess("Vehicle " + reg.toUpperCase() + " and associated records deleted.");
            } catch (Exception e) {
                ConsolePrinter.printError(e.getMessage());
            }
        } else {
            ConsolePrinter.printInfo("Deletion cancelled.");
        }
    }

    public void displayAllVehicles() {
        List<Vehicle> list = vehicleService.getAllVehicles();
        if (list.isEmpty()) {
            ConsolePrinter.printInfo("No vehicles registered in the system.");
            return;
        }

        ConsolePrinter.printSubHeader("REGISTERED VEHICLES LIST (" + list.size() + " total)");
        System.out.println("+" + "-".repeat(95) + "+");
        System.out.printf("| %-12s | %-14s | %-8s | %-20s | %-12s | %-12s |%n",
                "Vehicle ID", "Reg Number", "Type", "Owner Name", "Mobile", "Base Toll");
        System.out.println("+" + "-".repeat(95) + "+");

        for (Vehicle v : list) {
            System.out.printf("| %-12s | %-14s | %-8s | %-20s | %-12s | ₹%-11.2f |%n",
                    v.vehicleId,
                    v.registrationNumber,
                    v.vehicleType,
                    v.owner.name,
                    v.owner.mobileNumber,
                    v.calculateToll());
        }
        System.out.println("+" + "-".repeat(95) + "+");
    }
}
