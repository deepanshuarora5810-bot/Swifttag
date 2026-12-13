# FASTag Toll Management System
**Core Java Console-Based Academic Application (Without Database)**

---

## 1. Project Overview
The **FASTag Toll Management System** is an enterprise-grade, console-based academic project built exclusively using **Core Java (Java 8+)**. Designed to mimic the electronic toll collection infrastructure overseen by the National Highways Authority of India (NHAI), the application implements vehicle registration, FASTag RFID wallet issuance, automated toll deduction with runtime polymorphism, blacklist surveillance, financial transaction auditing, and file-based data persistence—**without requiring any SQL database, JDBC, Spring Boot, or external frameworks**.

The project contains **43 separate Java source files (`.java`)**, adhering strictly to the Single Responsibility Principle, modular design patterns, encapsulation, inheritance, polymorphism, and Java Collections Framework fundamentals.

---

## 2. Technology Stack & Constraints
* **Language**: Core Java (JDK 8 / 11 / 17 / 21+)
* **Architecture**: Layered Architecture (Model-Repository-Service-Menu-Main)
* **Design Patterns**: Repository Pattern, Singleton Pattern, Factory Method, Strategy/Polymorphic Calculation
* **Persistence**: Java Object Serialization (`ObjectOutputStream` / `ObjectInputStream`) into binary `.ser` files (No SQL / No JDBC)
* **Collections**: `ArrayList`, `HashMap`, `HashSet`, `LinkedHashMap`
* **Precision**: `BigDecimal` for all currency and monetary calculations
* **Input Handling**: `java.util.Scanner` with defensive validation and regex

---

## 3. Project Directory & Package Structure (43 Java Files)

```
untitled folder/
├── data/
│   └── fastag_datastore.ser       # Binary persistence file (auto-generated)
├── bin/                           # Compiled .class binaries (43 classes)
├── src/
│   ├── exception/                 # Custom Exception Hierarchy (5 files)
│   │   ├── BlacklistedVehicleException.java
│   │   ├── DuplicateVehicleException.java
│   │   ├── InsufficientBalanceException.java
│   │   ├── InvalidFastagException.java
│   │   └── VehicleNotFoundException.java
│   ├── interfaces/                # Abstraction Contracts (3 files)
│   │   ├── PaymentProcessor.java
│   │   ├── Rechargeable.java
│   │   └── TollCalculable.java
│   ├── main/                      # Application Entry Point (1 file)
│   │   └── FastagApplication.java
│   ├── menu/                      # Console UI & Submenus (6 files)
│   │   ├── AdminMenu.java
│   │   ├── FastagMenu.java
│   │   ├── ReportMenu.java
│   │   ├── TransactionMenu.java
│   │   ├── UserMenu.java
│   │   └── VehicleMenu.java
│   ├── model/                     # Domain Entities & OOP Hierarchy (10 files)
│   │   ├── Admin.java
│   │   ├── Bike.java
│   │   ├── Bus.java
│   │   ├── Car.java
│   │   ├── FastagAccount.java
│   │   ├── TollPlaza.java
│   │   ├── Transaction.java
│   │   ├── Truck.java
│   │   ├── Vehicle.java
│   │   └── VehicleOwner.java
│   ├── repository/                # In-Memory Collection Repositories (4 files)
│   │   ├── BlacklistRepository.java
│   │   ├── FastagRepository.java
│   │   ├── TransactionRepository.java
│   │   └── VehicleRepository.java
│   ├── service/                   # Business Logic & Rules (8 files)
│   │   ├── AdminService.java
│   │   ├── BlacklistService.java
│   │   ├── FastagService.java
│   │   ├── RechargeService.java
│   │   ├── ReportService.java
│   │   ├── TollService.java
│   │   ├── TransactionService.java
│   │   └── VehicleService.java
│   └── util/                      # Helpers, Utilities & Persistence (6 files)
│       ├── ConsolePrinter.java
│       ├── DataStore.java
│       ├── DateTimeUtil.java
│       ├── FileManager.java
│       ├── IDGenerator.java
│       └── InputValidator.java
├── TestRunner.java                # Automated 20-Point Test Suite
└── README.md                      # Comprehensive Academic Project Documentation
```

### Package-Wise File Count Summary
| Package | Description | File Count |
| :--- | :--- | :--- |
| `model` | Domain entities, abstract classes, vehicle hierarchy | **10** |
| `service` | Business logic, payment processing, transaction verification | **8** |
| `exception` | Checked custom exception classes | **5** |
| `interfaces` | Contracts for toll calculation, recharge, and payments | **3** |
| `util` | Validation, thread-safe ID generator, formatting, file I/O | **6** |
| `repository`| In-memory collection data access abstractions | **4** |
| `menu` | Interactive submenus, input prompting, table rendering | **6** |
| `main` | Application bootstrap and top-level lifecycle control | **1** |
| **Total** | **Separate Java Source Files** | **43** |

---

## 4. Object-Oriented Programming (OOP) Implementation Mapping

### 1. Encapsulation
* All entity fields are declared `private` with public accessors and mutators.
* Validation rules are strictly enforced inside setters and domain methods (e.g., negative balance checks in `FastagAccount.deduct()`).
* **Classes**: `model.VehicleOwner`, `model.FastagAccount`, `model.Vehicle`, `model.Transaction`, `model.Admin`.

### 2. Inheritance
* `model.Vehicle` serves as the `abstract` parent class containing common properties (`vehicleId`, `registrationNumber`, `owner`, `registrationDate`).
* Four subclasses inherit from `Vehicle`:
  * `model.Car` (adds `seatingCapacity`, `fuelType`)
  * `model.Bike` (adds `engineCc`)
  * `model.Bus` (adds `passengerCapacity`, `category`)
  * `model.Truck` (adds `axleCount`, `loadCapacityTons`)

### 3. Runtime Polymorphism (Dynamic Method Dispatch)
* The `model.Vehicle` parent class defines an abstract method:
  ```java
  public abstract BigDecimal calculateToll();
  ```
* Each vehicle subclass overrides `calculateToll()` with specific toll rates:
  * `Car` -> ₹100.00
  * `Bike` -> ₹50.00
  * `Bus` -> ₹200.00
  * `Truck` -> ₹250.00
* In `TollService.java`, the exact toll amount is calculated dynamically at runtime without conditional `instanceof` checks:
  ```java
  Vehicle vehicle = vehicleRepository.findByRegistrationNumber(cleanReg).get();
  BigDecimal tollAmount = vehicle.calculateToll(); // Dispatches to Car, Bike, Bus, or Truck
  ```

### 4. Compile-time Polymorphism (Method Overloading)
* **Method Overloading**: Overloaded `calculateToll()` vs `calculateToll(boolean isPeakHour)` in `Vehicle` and subclasses.
* **Constructor Overloading**:
  * `VehicleOwner(ownerId, name, mobile)` vs `VehicleOwner(ownerId, name, mobile, email, address)`
  * `FastagAccount(fastagId, regNumber)` vs `FastagAccount(fastagId, regNumber, initialBalance)`
  * `Transaction(...)` with recharge vs toll-deduction parameter signatures.

### 5. Abstraction
* **Abstract Classes**: `model.Vehicle` cannot be instantiated directly; it defines a template.
* **Interfaces**:
  * `interfaces.TollCalculable`: Contract for vehicles requiring toll determination.
  * `interfaces.Rechargeable`: Contract for prepaid wallet entities.
  * `interfaces.PaymentProcessor`: Contract for financial deduction services.

### 6. Composition and Association
* `model.Vehicle` **has-a** `model.VehicleOwner` (Composition).
* `model.FastagAccount` is associated with a vehicle registration number.
* `model.Transaction` holds an association with both a FASTag account and a Toll Plaza.

### 7. Static and Final Keywords
* `final` classes for utility helpers (`InputValidator`, `IDGenerator`, `DateTimeUtil`, `ConsolePrinter`, `FileManager`) preventing inheritance.
* `final` constant fields for status codes, regex patterns, and toll rates.
* `static` utility methods and thread-safe sequences (`AtomicLong`).

---

## 5. Collections Framework Usage

| Collection | Class / Location | Specific Purpose in Project |
| :--- | :--- | :--- |
| `ArrayList<Vehicle>` | `DataStore.vehicleList` | Maintains an ordered master list of all registered vehicles for indexing and display. |
| `HashMap<String, Vehicle>` | `DataStore.vehicleMap` | Provides $O(1)$ constant-time lookup of vehicle records keyed by uppercase registration number. |
| `HashMap<String, FastagAccount>` | `DataStore.fastagMap` | Fast key-value mapping of `fastagId` to `FastagAccount`. |
| `HashMap<String, FastagAccount>` | `DataStore.vehicleToFastagMap` | Maps vehicle registration number to linked FASTag account for RFID sensor detection. |
| `HashSet<String>` | `DataStore.blacklistedVehicles` | Provides $O(1)$ high-speed containment checks to block blacklisted vehicles instantly at toll lanes. |
| `LinkedHashMap<String, Transaction>`| `DataStore.transactionMap` | Preserves chronological insertion order for transaction history and statements. |

---

## 6. Custom Exception Handling

| Exception Class | Trigger Condition | Handled In |
| :--- | :--- | :--- |
| `DuplicateVehicleException` | Attempting to register an existing vehicle registration number. | `VehicleService`, `VehicleMenu` |
| `VehicleNotFoundException` | Vehicle not found in registry during toll, FASTag creation, or search. | `VehicleService`, `TollService`, `FastagService` |
| `InvalidFastagException` | Attempting toll deduction or recharge on a missing, inactive, or blocked FASTag. | `FastagService`, `RechargeService`, `TollService` |
| `InsufficientBalanceException` | Wallet balance is lower than required vehicle toll fee. Money is **not** deducted. | `FastagAccount.deduct()`, `TollService` |
| `BlacklistedVehicleException` | Stolen, flagged, or police-alerted vehicle attempts toll passage. Toll barrier locks. | `TollService`, `FastagApplication` |

---

## 7. File Handling & Data Persistence

The project implements safe object serialization to maintain application state across runs:
* **Storage Location**: `data/fastag_datastore.ser`
* **Technology**: `java.io.ObjectOutputStream`, `java.io.ObjectInputStream`, `java.io.FileOutputStream`, `java.io.FileInputStream`
* **Architecture**:
  * On program start, `FastagApplication` detects if `data/fastag_datastore.ser` exists and prompts the user to load previous records.
  * On exit (or via Admin Dashboard Option 5), current in-memory records are serialized to disk.
  * If no save file exists, default seed records are automatically loaded to enable immediate testing.

---

## 8. Step-by-Step Execution Instructions

### Running via Terminal / Command Line
1. **Navigate to the project root directory**:
   ```bash
   cd "/Users/deepanshu/Desktop/untitled folder"
   ```

2. **Compile all 43 Java source files**:
   ```bash
   mkdir -p bin
   javac -d bin $(find src -name "*.java")
   ```

3. **Run the Automated Test Suite (Verifies all 20 scenarios)**:
   ```bash
   javac -cp bin -d bin TestRunner.java
   java -ea -cp bin TestRunner
   ```

4. **Launch the Interactive Console Application**:
   ```bash
   java -cp bin main.FastagApplication
   ```

### Running in IntelliJ IDEA / VS Code / Eclipse
1. Open the project folder in your IDE.
2. Mark the `src` folder as the **Sources Root** (`File -> Project Structure -> Modules -> Sources`).
3. Set JDK version to **Java 8 or higher** (Java 17 / 21 recommended).
4. Run `main.FastagApplication.java`.

---

## 9. Predefined Demo Data (For Instant Testing)

| Vehicle Number | Vehicle Type | Owner Name | FASTag ID | Balance | Status | Note |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `DL01AB1234` | Car | Rahul Sharma | `FTAG-5001` | ₹500.00 | `ACTIVE` | Normal Car toll test (₹100) |
| `GJ01XY9876` | Bike | Priya Patel | `FTAG-5002` | ₹150.00 | `ACTIVE` | Normal Bike toll test (₹50) |
| `RJ14PA3344` | Bus | Intercity Travels | `FTAG-5003` | ₹800.00 | `ACTIVE` | Normal Bus toll test (₹200) |
| `MH12TR5566` | Truck | National Logistics | `FTAG-5004` | ₹50.00 | `ACTIVE` | **Low Balance Test** (Toll ₹250 > ₹50) |
| `CH01BL9999` | Car | Amit Verma | `FTAG-5005` | ₹1000.00| `ACTIVE` | **Blacklist Test** (Stolen Vehicle Alert) |

* **Admin Login**:
  * **Username**: `admin`
  * **Password**: `admin123`

---

## 10. Sample Console Outputs

### 1. Main Menu
```
*****************************************************************
*            FASTAG ELECTRONIC TOLL COLLECTION SYSTEM           *
*              Ministry of Road Transport & Highways            *
*                 National Highways Authority of India          *
*****************************************************************

========== FASTAG TOLL MANAGEMENT SYSTEM ==========
 1. Admin Login
 2. Register Vehicle
 3. Create FASTag Account
 4. Recharge FASTag Wallet
 5. Process Toll Payment (Automatic RFID Deduction)
 6. View Vehicle Details
 7. View FASTag Details
 8. Transaction History
 9. Blacklist Management
10. Generate Reports
11. Exit
===================================================
```

### 2. Successful Toll Receipt
```
+============================================================+
|            NATIONAL HIGHWAYS AUTHORITY OF INDIA            |
|               FASTag ELECTRONIC TOLL RECEIPT               |
+------------------------------------------------------------+
| Receipt / Txn ID      : TXN-77742-100001                   |
| Date & Time           : 25-11-2026 00:17:57                |
| Toll Plaza            : Kherki Daula Toll Plaza            |
| Vehicle Number        : DL01AB1234                         |
| Vehicle Type          : Car                                |
| Owner Name            : Rahul Sharma                       |
+------------------------------------------------------------+
| Toll Fee Deducted     : ₹100.00                            |
| Remaining Balance     : ₹400.00                            |
| Payment Mode          : FASTag RFID Auto-Debit             |
| Payment Status        : SUCCESS                            |
+============================================================+
|               Have a Safe & Smooth Journey!                |
+============================================================+
```

### 3. Executive Metrics Report
```
=================================================================
   EXECUTIVE SUMMARY & SYSTEM METRICS
=================================================================
+--------------------------------------------------+
| Total Registered Vehicles     : 5                |
| Total Active FASTag Accounts  : 5                |
| Total Blacklisted Vehicles    : 1                |
+--------------------------------------------------+
| Total Toll Transactions       : 4                |
| Total Toll Revenue Collected  : ₹550.00          |
+--------------------------------------------------+
| Total Wallet Top-ups          : 3                |
| Total Wallet Funds Recharged  : ₹1500.00         |
+--------------------------------------------------+
```

---

## 11. Comprehensive College Viva Questions & Answers

### General Java & Architecture
**Q1: Why did you not use a database like MySQL in this project?**
> *Answer*: The primary objective of this project is to demonstrate mastery of Core Java concepts—specifically the Java Collections Framework (`ArrayList`, `HashMap`, `HashSet`, `LinkedHashMap`), object serialization (`ObjectOutputStream`/`ObjectInputStream`), and memory management without relying on external DBMS drivers.

**Q2: How does the application maintain data after the program closes?**
> *Answer*: Through Java Object Serialization. The `FileManager` class writes the entire in-memory `DataStore` object into a binary file (`data/fastag_datastore.ser`). When the application restarts, `FileManager.loadData()` reads and deserializes the object graph back into memory.

**Q3: Why is `BigDecimal` used for toll amounts instead of `double` or `float`?**
> *Answer*: Floating-point numbers (`double`/`float`) suffer from binary rounding errors (e.g., $0.1 + 0.2 \neq 0.3$). In financial and banking systems like FASTag, precision is mandatory. `BigDecimal` provides arbitrary-precision signed decimal numbers suitable for monetary calculations.

---

### Object-Oriented Programming (OOP)
**Q4: How is Runtime Polymorphism demonstrated in your code?**
> *Answer*: The abstract parent class `Vehicle` declares `public abstract BigDecimal calculateToll()`. Each subclass (`Car`, `Bike`, `Bus`, `Truck`) provides its own implementation. In `TollService.java`, the call is simply:
> ```java
> Vehicle vehicle = vehicleRepository.findByRegistrationNumber(reg).get();
> BigDecimal toll = vehicle.calculateToll();
> ```
> At runtime, the JVM uses dynamic method dispatch to call the appropriate subclass method without needing if-else or switch statements.

**Q5: What is the difference between Method Overriding and Method Overloading in your project?**
> *Answer*:
> * **Method Overriding (Runtime Polymorphism)**: `Car`, `Bike`, `Bus`, and `Truck` override `calculateToll()` defined in `Vehicle`.
> * **Method Overloading (Compile-time Polymorphism)**: In `Vehicle.java`, we overload `calculateToll()` with `calculateToll(boolean isPeakHour)`, allowing alternative parameters at compile time.

**Q6: What is the purpose of an abstract class vs an interface here?**
> *Answer*:
> * `Vehicle` is an **abstract class** because all vehicles share common attributes (`vehicleId`, `registrationNumber`, `owner`) and state.
> * `TollCalculable`, `Rechargeable`, and `PaymentProcessor` are **interfaces** representing capabilities/contracts that can be implemented by unrelated classes (e.g., `FastagAccount` implements `Rechargeable`).

**Q7: Explain the relationship between `Vehicle` and `VehicleOwner`.**
> *Answer*: It is an example of **Composition / Association** ("has-a" relationship). A `Vehicle` object holds a reference to a `VehicleOwner` object.

---

### Collections Framework
**Q8: Why did you choose `HashSet` for blacklisted vehicles?**
> *Answer*: `HashSet` is backed by a hash table. Its `contains(vehicleNumber)` operation runs in $O(1)$ constant time on average. At a physical toll booth where vehicles pass continuously, checking blacklist status must be instantaneous.

**Q9: What is the difference between `HashMap` and `LinkedHashMap` in this project?**
> *Answer*:
> * `HashMap` is used in `vehicleMap` and `fastagMap` for fastest possible key-based search ($O(1)$) where order does not matter.
> * `LinkedHashMap` is used in `transactionMap` to preserve the chronological insertion order of financial audits and customer statements.

**Q10: Why did you override `equals()` and `hashCode()` in `Vehicle` and `FastagAccount`?**
> *Answer*: Java hash-based collections (`HashMap`, `HashSet`) use `hashCode()` to find the bucket and `equals()` to resolve collision checks. Without overriding them, two distinct vehicle objects with the same registration number would not be recognized as equal.

---

### Exception Handling & Concurrency
**Q11: Why are custom exceptions created instead of using standard Java exceptions?**
> *Answer*: Custom exceptions like `InsufficientBalanceException`, `VehicleNotFoundException`, and `BlacklistedVehicleException` provide domain-specific meaning, making error logs readable and allowing dedicated recovery logic (e.g., diverting to cash lanes or locking toll barriers).

**Q12: Why is `synchronized` used on `FastagAccount.recharge()` and `FastagAccount.deduct()`?**
> *Answer*: If multiple toll booths or simultaneous recharge requests access the same account concurrently, race conditions could corrupt the wallet balance. The `synchronized` keyword ensures thread-safe, atomic transactions.
