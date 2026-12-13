# FASTag Toll Management System - Complete Project Explanation

This document is written in simple English to help any student understand, explain, and present this project during a college practical examination or viva.

---

## 1. Project Introduction
The **FASTag Toll Management System** is a console-based Core Java application that simulates how automated toll plazas work on Indian highways.

In this system:
* Vehicles (Car, Bike, Bus, Truck) are registered with their owner details.
* Each vehicle is linked to a prepaid **FASTag Wallet**.
* When a vehicle passes through a toll plaza, the system identifies the vehicle type, calculates the toll fee, and automatically deducts money from the FASTag wallet.
* If a vehicle has low balance, the payment fails with an error message.
* If a vehicle is blacklisted (for example, a stolen vehicle), toll access is blocked.
* All transactions (recharges and toll payments) are recorded.
* The system saves all data to a local file so data is not lost when the program closes.

---

## 2. Project Objectives
1. Implement all major **Object-Oriented Programming (OOP)** concepts practically.
2. Use the **Java Collections Framework** (`ArrayList`, `HashMap`, `HashSet`, `LinkedHashMap`) for in-memory storage without using any SQL database or JDBC.
3. Demonstrate custom checked exceptions (`InsufficientBalanceException`, `VehicleNotFoundException`, etc.).
4. Implement basic **File Handling** using Java Object Serialization.
5. Create an interactive, user-friendly console menu.

---

## 3. Explanation of Packages

The project is organized into 8 packages:

| Package Name | Purpose in Simple Words |
| :--- | :--- |
| **`model`** | Contains classes that hold data (Vehicle, Car, Bike, FastagAccount, Transaction, etc.). |
| **`interfaces`** | Contains interfaces that define rules/contracts (TollCalculable, Rechargeable, PaymentProcessor). |
| **`exception`** | Contains custom exception classes for handling errors. |
| **`repository`** | Contains classes that directly interact with Collections to save, find, and delete data. |
| **`service`** | Contains business logic (calculating tolls, deducting balance, checking blacklist). |
| **`util`** | Contains helper tools (input validator, ID generator, date formatting, console printing, file saving). |
| **`menu`** | Contains console screens and submenus where users choose options. |
| **`main`** | Contains the starting point of the program (`FastagApplication.java`). |

---

## 4. Explanation of Important Classes

### A. Model Classes
1. **`Vehicle` (Abstract Class)**:
   * Parent class for all vehicles.
   * Stores common variables: `vehicleId`, `registrationNumber`, `vehicleType`, and `owner`.
   * Has an abstract method: `public abstract BigDecimal calculateToll();`
2. **`Car`, `Bike`, `Bus`, `Truck` (Subclasses)**:
   * Inherit from `Vehicle`.
   * Each class overrides `calculateToll()` with its specific rate:
     * Car: ₹100.00
     * Bike: ₹50.00
     * Bus: ₹200.00
     * Truck: ₹250.00
3. **`VehicleOwner`**:
   * Stores owner details (`ownerId`, `name`, `mobileNumber`, `email`, `address`).
4. **`FastagAccount`**:
   * Stores FASTag details: `fastagId`, `vehicleRegNumber`, `balance`, and `status` (ACTIVE/INACTIVE/BLOCKED).
   * Has `recharge(amount)` to add money and `deduct(amount)` to cut money.
5. **`Transaction`**:
   * Stores record of every payment: `transactionId`, `amount`, `balanceAfter`, `timestamp`, and `status`.
6. **`Admin`**:
   * Stores admin username and password (`admin` / `admin123`).

### B. Service Classes
1. **`VehicleService`**:
   * Registers new vehicles and prevents duplicate registration numbers.
   * Finds, updates, and deletes vehicles.
2. **`FastagService`**:
   * Creates new FASTag accounts and links them to vehicles.
   * Checks balance and changes account status.
3. **`RechargeService`**:
   * Adds money to FASTag wallet.
   * Checks that the amount is greater than zero.
4. **`TollService`**:
   * Main toll collection logic.
   * Checks if vehicle exists $\rightarrow$ checks blacklist $\rightarrow$ checks balance $\rightarrow$ deducts toll $\rightarrow$ generates receipt.
5. **`BlacklistService`**:
   * Adds or removes vehicles from the blacklist.
6. **`ReportService`**:
   * Generates summary reports (total collections, total recharges, balance report).

### C. Repository Classes
1. **`VehicleRepository`**: Manages `HashMap<String, Vehicle>` and `ArrayList<Vehicle>`.
2. **`FastagRepository`**: Manages `HashMap<String, FastagAccount>`.
3. **`TransactionRepository`**: Manages `ArrayList<Transaction>`.
4. **`BlacklistRepository`**: Manages `HashSet<String>`.

### D. Utility Classes
1. **`DataStore`**: In-memory database holding all lists and maps.
2. **`FileManager`**: Reads and writes data to disk (`data/fastag_datastore.ser`).
3. **`InputValidator`**: Validates number plate format and 10-digit mobile numbers.
4. **`IDGenerator`**: Simple counter that generates unique IDs like `VEH-1001`, `FTAG-5001`, `TXN-100001`.
5. **`ConsolePrinter`**: Prints receipt boxes and numbered choice prompts.

---

## 5. Where Core Java OOP Concepts Are Used

### 1. Encapsulation
* **What it means**: Keeping variables private and providing public getter and setter methods.
* **Where used**:
  * In `Vehicle.java`, variables `vehicleId`, `registrationNumber`, and `owner` are `private`.
  * In `FastagAccount.java`, `balance` is `private`. Nobody can change the balance directly without calling `recharge()` or `deduct()`.

### 2. Inheritance
* **What it means**: A child class inherits properties and methods from a parent class using `extends`.
* **Where used**:
  * `Vehicle` is the parent class.
  * `Car extends Vehicle`
  * `Bike extends Vehicle`
  * `Bus extends Vehicle`
  * `Truck extends Vehicle`

### 3. Polymorphism
* **What it means**: "Many forms." One method call behaves differently depending on the object.
* **Where used**:
  * **Runtime Polymorphism (Method Overriding)**:
    `Vehicle` declares `public abstract BigDecimal calculateToll();`.
    When `vehicle.calculateToll()` is called in `TollService`, Java automatically calls `Car.calculateToll()` if it is a car, or `Truck.calculateToll()` if it is a truck.
  * **Compile-Time Polymorphism (Method Overloading)**:
    `calculateToll()` without parameters vs `calculateToll(boolean isPeakHour)` with a boolean parameter.
    Also constructor overloading in `VehicleOwner`, `Vehicle`, and `FastagAccount`.

### 4. Abstraction
* **What it means**: Hiding internal implementation details and showing only essential features.
* **Where used**:
  * `Vehicle` is an **abstract class** because you cannot have a generic vehicle without knowing its type.
  * `TollCalculable`, `Rechargeable`, and `PaymentProcessor` are **interfaces**.

### 5. Composition ("Has-A" relationship)
* **What it means**: An object contains another object as a member.
* **Where used**:
  * A `Vehicle` **has-a** `VehicleOwner`.

---

## 6. Where Collections Are Used

| Collection | Class / Variable | Why this Collection was chosen |
| :--- | :--- | :--- |
| **`ArrayList`** | `DataStore.vehicleList` | Preserves the order in which vehicles were registered. Allows simple for-loop display. |
| **`HashMap`** | `DataStore.vehicleMap` | Key is vehicle registration number; value is Vehicle object. Gives instant $O(1)$ search. |
| **`HashSet`** | `DataStore.blacklistedVehicles` | Stores blacklisted vehicle numbers. Fast lookup to instantly check if a vehicle is blocked. |
| **`LinkedHashMap`** | `DataStore.transactionMap` | Stores transactions in the exact order they took place so statements print chronologically. |

---

## 7. Where Exception Handling Is Used

Custom checked exceptions extending `java.lang.Exception`:

1. **`InsufficientBalanceException`**:
   * Thrown when wallet balance is less than required toll fee.
   * **Important**: No money is deducted if this exception is thrown!
2. **`VehicleNotFoundException`**:
   * Thrown when an unregistered vehicle plate is entered.
3. **`DuplicateVehicleException`**:
   * Thrown when trying to register a vehicle number that already exists.
4. **`InvalidFastagException`**:
   * Thrown when a vehicle has no FASTag or the account is INACTIVE / BLOCKED.
5. **`BlacklistedVehicleException`**:
   * Thrown when a blacklisted vehicle tries to pay toll. The barrier remains locked!

---

## 8. Complete Application Execution Flow

```
1. User starts program -> FastagApplication.main()
2. Program checks if saved data file exists -> Loads it if yes, otherwise seeds demo records.
3. FIRST STEP - Admin Authentication Required:
   - System asks: Enter Admin Username: (default: admin)
   - System asks: Enter Admin Password: (default: admin123)
   - If invalid, prompts again or allows 'exit'.
   - If valid -> "Login Successful! Welcome, Chief Toll Administrator."
4. Admin Dashboard opens containing all operational tasks:
   1. Register Vehicle
   2. Create FASTag Account
   3. Recharge FASTag Wallet
   4. Process Toll Payment (Automatic RFID Deduction)
   5. View Vehicle Details
   6. View FASTag Details
   7. Transaction History
   8. Blacklist Management
   9. Generate Reports
   10. Logout & Exit
5. User selects any task:
   - Available vehicles are shown as numbered choices [1], [2], [3]...
   - User simply presses a number to choose.
6. When user selects 10 (Logout & Exit):
   - Program prompts to save all data to disk.
   - Saves into "data/fastag_datastore.ser".
```

---

## 9. Toll Deduction Logic (Step-by-Step)

When the user chooses **Option 5 (Process Toll Payment)**:

1. **Step 1**: The user selects or enters the vehicle registration number.
2. **Step 2**: `TollService` checks if the vehicle exists in `VehicleRepository`. If not found, throws `VehicleNotFoundException`.
3. **Step 3**: `TollService` checks if the vehicle is in `BlacklistRepository` (`HashSet`). If blacklisted, throws `BlacklistedVehicleException` and locks the toll barrier.
4. **Step 4**: `TollService` checks if a FASTag account is linked. If not, throws `InvalidFastagException`.
5. **Step 5**: `TollService` checks if FASTag status is `ACTIVE`. If INACTIVE or BLOCKED, throws `InvalidFastagException`.
6. **Step 6**: Toll fee is calculated using polymorphism:
   ```java
   BigDecimal tollAmount = vehicle.calculateToll();
   ```
7. **Step 7**: `FastagAccount.deduct(tollAmount)` is called:
   * If balance is less than toll amount, throws `InsufficientBalanceException`.
   * If balance is sufficient, subtracts toll amount from wallet.
8. **Step 8**: A `Transaction` record is saved with status `SUCCESS`.
9. **Step 9**: A toll receipt is printed on the console showing:
   * Receipt ID, Date & Time, Toll Plaza name, Vehicle number, Vehicle type, Owner name, Toll amount deducted, Remaining balance.

---

## 10. Wallet Recharge Logic (Step-by-Step)

When the user chooses **Option 4 (Recharge FASTag Wallet)**:

1. The user selects the vehicle from the numbered list.
2. The user enters the recharge amount in rupees.
3. `RechargeService` checks that `amount > 0`. If 0 or negative, rejects with an error.
4. `FastagAccount.recharge(amount)` adds the amount to current balance:
   ```java
   this.balance = this.balance.add(amount);
   ```
5. A new `Transaction` is created with type `RECHARGE`.
6. An updated recharge receipt is displayed on screen.

---

## 11. Quick Viva Questions & Simple Answers

**Q1: What is the main parent class in your project?**
> *Answer*: `Vehicle` is the abstract parent class. It is extended by `Car`, `Bike`, `Bus`, and `Truck`.

**Q2: How does your project calculate toll without using if-else for vehicle types?**
> *Answer*: By using Runtime Polymorphism (Method Overriding). Every child class implements its own `calculateToll()` method. When we call `vehicle.calculateToll()`, Java automatically executes the method of the child class.

**Q3: Where is the data stored? Is there a database?**
> *Answer*: No database is used. Data is stored in memory using Java Collections (`ArrayList`, `HashMap`, `HashSet`, `LinkedHashMap`). For permanent storage, data is saved into a file (`data/fastag_datastore.ser`) using Java Object Serialization.

**Q4: Why did you use `HashSet` for blacklisted vehicles?**
> *Answer*: Because `HashSet.contains()` works in $O(1)$ constant time, which is the fastest way to check whether a vehicle is blacklisted before opening the toll barrier.

**Q5: Why did you use `BigDecimal` instead of `double`?**
> *Answer*: `double` can have precision rounding issues with decimal values. `BigDecimal` provides exact precision, which is required for money and financial calculations.
