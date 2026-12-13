# JDBC & MySQL Viva Notes — FASTag Toll Management System

Simple, beginner-friendly notes explaining how this project connects to MySQL using **Core Java JDBC** (no Spring Boot, no Hibernate, no ORM).

---

## 1. Core JDBC Concepts

### What is JDBC?
**JDBC (Java Database Connectivity)** is a standard Java API (`java.sql`) that allows Java programs to connect to relational databases like MySQL, run SQL queries (`SELECT`, `INSERT`, `UPDATE`, `DELETE`), and read results back into Java objects.

### What is `DriverManager`?
`DriverManager` is a built-in Java class that manages loaded JDBC drivers and creates a connection to the database when you call:
```java
Connection con = DriverManager.getConnection(url, username, password);
```

### What is `Connection`?
`Connection` is an interface representing an **active session (bridge)** between your Java application and the MySQL database. You use it to create SQL statements, control transactions (`commit` / `rollback`), and close the session when finished.

### What is `PreparedStatement`?
`PreparedStatement` is used to execute **parameterized SQL queries** with `?` placeholders:
```java
String sql = "SELECT * FROM vehicles WHERE registration_number = ?";
PreparedStatement ps = con.prepareStatement(sql);
ps.setString(1, "DL01AB1234");
```
**Why use it instead of `Statement`?**
- Safer: prevents **SQL Injection** attacks.
- Cleaner: no manual string concatenation or quoting.
- Faster: MySQL can precompile and reuse the query plan.

### What is `ResultSet`?
`ResultSet` is a cursor/table object returned by `executeQuery()`. It holds the rows returned by a `SELECT` query. You loop through rows with `while (rs.next())` and read columns using `rs.getString("column_name")`, `rs.getInt(...)`, `rs.getBigDecimal(...)`, etc.

### What is `executeQuery()`?
Used for **`SELECT`** statements that return rows. It returns a `ResultSet`.
```java
ResultSet rs = ps.executeQuery();
```

### What is `executeUpdate()`?
Used for **`INSERT`, `UPDATE`, `DELETE`** statements that modify data. It returns an `int` representing the number of affected rows.
```java
int rows = ps.executeUpdate();
```

### What is `commit()`?
Makes all SQL changes in the current transaction **permanent** in the database. Used when `con.setAutoCommit(false)` is set.

### What is `rollback()`?
**Undoes** all SQL changes in the current transaction if any step fails—keeping the database consistent (for example, preventing a wallet balance deduction if inserting the transaction record fails).

---

## 2. How Java Connects to MySQL in This Project
```text
Menu (AdminMenu / UserMenu / etc.)
        ↓
Service (TollService, RechargeService, VehicleService, AdminService, ...)
        ↓
Repository (VehicleRepository, FastagRepository, TransactionRepository, BlacklistRepository)
        ↓  calls DBConnection.getConnection()
DriverManager + MySQL Connector/J (mysql-connector-j-26.10.0.jar)
        ↓
MySQL Server (localhost:3306 / database: college)
```

In [`src/util/DBConnection.java`](../src/util/DBConnection.java):
- Credentials are read from environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, with defaults:
  - URL: `jdbc:mysql://localhost:3306/college`
  - User: `root`
  - Password: read from `DB_PASSWORD` environment variable (empty by default so no password is hardcoded)

---

## 3. How Collections Were Replaced with MySQL Tables

| Previous In-Memory Collection (`DataStore`) | New MySQL Table (`college`) | Repository Class |
| :--- | :--- | :--- |
| `ArrayList<Vehicle>` & `HashMap<String, Vehicle>` | `vehicles` + `vehicle_owners` | `VehicleRepository` |
| `HashMap<String, FastagAccount>` (by ID & Reg) | `fastag_accounts` | `FastagRepository` |
| `ArrayList<Transaction>` & `LinkedHashMap<String, Transaction>` | `transactions` | `TransactionRepository` |
| `HashSet<String>` & `HashMap<String, String>` (reasons) | `blacklisted_vehicles` | `BlacklistRepository` |
| Single `Admin` object | `admins` | `AdminService` / `DataStore` |
| Single `TollPlaza` object | `toll_plazas` | `DataStore` |

All permanent data now lives in **MySQL**, so closing and restarting the program keeps every change.

---

## 4. How Primary Keys and Foreign Keys Work
- **Primary Key (PK):** Uniquely identifies each row in a table (cannot be `NULL` or duplicated).
  - Example: `vehicle_id` in `vehicles`, `fastag_id` in `fastag_accounts`, `transaction_id` in `transactions`, `owner_id` in `vehicle_owners`.
- **Foreign Key (FK):** Links one table to a unique column (usually PK or UNIQUE) in another table to maintain **referential integrity**.
  - `vehicles.owner_id` → `vehicle_owners.owner_id`
  - `fastag_accounts.vehicle_reg_number` → `vehicles.registration_number`
  - `transactions.fastag_id` → `fastag_accounts.fastag_id`
  - `transactions.vehicle_reg_number` → `vehicles.registration_number`
  - `transactions.plaza_id` → `toll_plazas.plaza_id` (`NULL` allowed for online wallet recharges)
  - `blacklisted_vehicles.vehicle_reg_number` → `vehicles.registration_number`

---

## 5. 15 Possible College Viva Questions & Simple Answers

1. **What is JDBC?**
   JDBC stands for Java Database Connectivity. It is the standard Java API used to connect Java applications to databases like MySQL and run SQL queries.

2. **Why did you switch from Java Collections to MySQL?**
   Collections store data only in RAM, so everything disappears when the program closes. MySQL provides permanent storage, relational integrity (foreign keys), indexing, and transaction safety.

3. **What is the JDBC URL format?**
   `jdbc:mysql://localhost:3306/college` — `jdbc` is the API, `mysql` is the database, `localhost` is the server, `3306` is the port, and `college` is the database name.

4. **What is `mysql-connector-j-26.10.0.jar`?**
   It is the official MySQL JDBC Driver JAR that translates Java JDBC calls into commands understood by MySQL Server.

5. **What is the difference between `executeQuery()` and `executeUpdate()`?**
   `executeQuery()` is for `SELECT` queries and returns a `ResultSet`. `executeUpdate()` is for `INSERT`, `UPDATE`, and `DELETE` and returns the number of affected rows.

6. **Why did you use `PreparedStatement` instead of `Statement`?**
   `PreparedStatement` uses `?` placeholders to prevent SQL Injection, keeps code cleaner, and improves performance when queries are run repeatedly.

7. **What does `rs.next()` do?**
   It moves the `ResultSet` cursor forward to the next row and returns `true` if a row exists, or `false` if there are no more rows.

8. **What is a JDBC transaction and where did you use it?**
   A transaction groups multiple SQL statements into a single all-or-nothing unit. We use it in `TollService.processToll()`, `RechargeService.rechargeWallet()`, and `VehicleRepository.deleteByRegistrationNumber()`.

9. **What do `setAutoCommit(false)`, `commit()`, and `rollback()` do?**
   By default, MySQL saves every query immediately. `setAutoCommit(false)` starts a manual transaction; `commit()` saves all changes permanently; `rollback()` undoes everything if an error happens.

10. **What does `FOR UPDATE` do in `TollService.processToll()`?**
    It locks the selected `fastag_accounts` row until the transaction finishes so two simultaneous toll deductions cannot read an outdated balance and cause a wrong balance.

11. **What is `try-with-resources`?**
    A Java feature (`try (Connection con = ...; PreparedStatement ps = ...)`) that automatically closes database resources even if an exception occurs, preventing resource leaks.

12. **What is the difference between a Primary Key and a Unique Key?**
    A table can have only **one** Primary Key (never `NULL`), whereas it can have **multiple** Unique Keys (e.g., `vehicles` has `vehicle_id` as PK and `registration_number` as UNIQUE).

13. **Why is `plaza_id` `NULL` for wallet recharge transactions?**
    Because `transactions.plaza_id` has a foreign key referencing `toll_plazas(plaza_id)`. Online recharges do not happen at a physical toll plaza, so storing `NULL` preserves referential integrity.

14. **What is `SQLException`?**
    A checked exception thrown when a database error occurs (wrong password, server down, duplicate key, foreign key violation, bad SQL).

15. **How do you prevent duplicate IDs like `VEH-1001` when restarting the app?**
    `IDGenerator` queries MySQL for the highest existing numeric suffix in each table (`vehicles`, `fastag_accounts`, `transactions`, `vehicle_owners`) and increments from that value.
