# Campus Bank — ATM Banking Simulator (JavaFX • Multithreading • JDBC • MySQL)

**Student:** Riasat Raihan Noor  
**Course:** COMP228 — Java Programming (Centennial College)  
**Project Name:** `Wk12_Lab_ATMSimulator_RiasatNoor`  
**Environment:** Java 25 (or Java 21+), JavaFX SDK 25, MySQL 8+, MySQL Connector/J, Eclipse IDE (Standard JavaFX Project — No Maven Required)

> **Educational Simulation Only:** Uses fictional test accounts in a local MySQL database (`campus_atm_db`). Does not connect to any real bank, payment gateway, debit card, or real customer record.
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/587e1b14-d4e9-493a-8f3c-91c2addf7284" />
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/035ee3e7-4ee2-4db7-b749-c945a084f117" />
<img width="1912" height="1078" alt="image" src="https://github.com/user-attachments/assets/89656cdd-f459-41fe-90fb-40459db534aa" />
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/43a4d88f-3761-4f44-b142-f43534404736" />
<img width="1912" height="1073" alt="image" src="https://github.com/user-attachments/assets/841863ab-29e2-4448-81b8-367fa974051b" />
<img width="1918" height="1078" alt="image" src="https://github.com/user-attachments/assets/fa430301-50c2-4129-8eb5-529fa27f4254" />
<img width="1918" height="1078" alt="image" src="https://github.com/user-attachments/assets/4a648249-f902-421d-94d6-f7f0ff8342c2" />

YouTube: https://youtu.be/tgCAyoD2kss
---

## 1. Architecture (4-Package Layered Design)

| Package | Classes / Files | Responsibility |
| :--- | :--- | :--- |
| `application` | `MainApp.java`, `application.css` | JavaFX Login and Dashboard UI, input validation, `Task<?>` background execution, progress/busy states, and concurrency test dialog |
| `com.rn.week12.model` | `Login.java`, `Account.java`, `BankTransaction.java` | Immutable domain models with model-level validation (`BigDecimal` for currency, `LocalDateTime` for timestamps, masked account display) |
| `com.rn.week12.dao` | `DatabaseConnection.java`, `AccountDao.java`, `TransactionDao.java` | MySQL JDBC connections, `PreparedStatement` queries, and `try-with-resources` resource management |
| `com.rn.week12.service` | `AtmService.java`, `PinHasher.java` | Business logic, SHA-256 PIN hashing (`HexFormat`), atomic `commit`/`rollback` transactions, and `SELECT ... FOR UPDATE` row locking |

---

## 2. Sample Fictional Test Accounts

| Account Number | PIN | Customer Name | Starting Balance |
| :--- | :--- | :--- | :--- |
| `1001-2001` | `1234` | Alex Rivera | `$500.00` |
| `1001-2002` | `5678` | Priya Patel | `$1,250.00` |
| `1001-2003` | `4321` | Jordan Kim | `$300.00` |

---

## 3. Setup & Run Instructions

### Step 1: Create the MySQL Database
1. Open **MySQL Workbench** and connect to your local MySQL 8+ server (`localhost:3306`).
2. Open and execute `database/campus_atm_db.sql`.
3. Verify `DatabaseConnection.java` matches your local MySQL username and password (`root` / `root` by default).

### Step 2: Configure the Eclipse JavaFX Project
1. In Eclipse, create a new JavaFX Project (or Java Project) named `Wk12_Lab_ATMSimulator_RiasatNoor` with `module-info.java` enabled.
2. Add the `src/` packages (`application`, `com.rn.week12.model`, `com.rn.week12.dao`, `com.rn.week12.service`), `database/campus_atm_db.sql`, and this `README.md`.
3. Open **Project Properties → Java Build Path → Libraries**:
   - Add your **JavaFX SDK `lib` JARs** to the **Modulepath**.
   - Add **`mysql-connector-j-x.x.x.jar`** to the **Classpath**.
4. Right-click `src/application/MainApp.java` → **Run As → Java Application**.
   - If JavaFX runtime components are not auto-detected, open **Run Configurations → Arguments → VM arguments** and add:
     ```text
     --module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml
     ```

---

## 4. Testing Checklist

| Test Case | Action | Expected Result |
| :--- | :--- | :--- |
| **Invalid Login** | Enter `1001-2001` with PIN `9999` | Access denied; stored PIN is never displayed |
| **Valid Login** | Enter `1001-2001` with PIN `1234` | Dashboard opens showing `Alex Rivera`, `****-2001`, and `$500.00` |
| **Invalid Amount** | Enter `0`, `-10`, `abc`, or `12.345` | Rejected with validation error; no database changes |
| **Deposit** | Deposit `50.00` | Balance increases by `$50.00`; new `DEPOSIT` row appears at top of history |
| **Withdrawal** | Withdraw `20.00` | Balance decreases by `$20.00`; new `WITHDRAWAL` row appears at top of history |
| **Insufficient Funds** | Withdraw an amount greater than balance | Rejected with insufficient-funds message; balance unchanged |
| **Concurrent Withdrawals** | Click **Run Concurrent Withdrawal Test** | One thread succeeds, one is rejected; balance never goes negative |
| **Database Unavailable** | Stop MySQL service and click **Refresh Balance** | Friendly error message shown; UI remains responsive |

---

## 5. Multithreading Architecture & UI Responsiveness

### Why JDBC Operations Must Stay Off the JavaFX Application Thread
JavaFX processes all user input, layout calculations, animations, and screen repaints sequentially on a single thread called the **JavaFX Application Thread**. Database calls over JDBC involve network I/O, query execution, disk reads, and potential lock waits. Running JDBC directly inside a button event handler blocks the JavaFX Application Thread until MySQL responds, freezing the window and making the application appear unresponsive—especially if the database server is slow or offline.

### Where Background Threads Are Used
In `MainApp`, every operation that communicates with MySQL runs off the JavaFX Application Thread inside a `javafx.concurrent.Task` launched on a daemon worker thread via `runTask(Task<?>)`:

* **Login Authentication:** `service.login(acctNum, pin)` hashes the PIN and checks credentials against `accounts` without blocking the Login screen.
* **Deposits and Withdrawals:** `moneyOperation(...)` runs `service.deposit(...)` or `service.withdraw(...)` and reloads recent transaction history on a background `Task`.
* **Balance Refresh & History Loading:** `refreshBalance(...)` and `loadHistory(...)` fetch the latest balance and up to 50 newest transactions without freezing the `TableView`.
* **Concurrency Demonstration:** `runConcurrencyTest(...)` launches two simultaneous worker threads via a fixed thread pool (`Executors.newFixedThreadPool(2)`) against the same account.

### JavaFX `Task` vs. Raw `Thread`
A raw `Thread` only executes a `Runnable` in the background; returning a computed value, propagating checked exceptions, or pushing results back to UI controls requires manual synchronization and explicit `Platform.runLater(...)` calls. JavaFX `Task` is designed for GUI concurrency: it executes `call()` on a worker thread, returns a typed result (such as `Account` or `List<BankTransaction>`), captures any background failure in `getException()`, and automatically invokes `setOnSucceeded` or `setOnFailed` on the JavaFX Application Thread.

### Thread-Safe UI Updates and Responsive Feedback
JavaFX scene-graph controls are not thread-safe and enforce thread confinement—modifying labels, buttons, or `TableView` items from a worker thread can corrupt rendering or throw runtime exceptions. All UI updates in `MainApp` occur strictly inside `Task` completion handlers on the JavaFX Application Thread. While background work executes, `setBusy(true, ...)` displays a `ProgressIndicator`, updates the status bar to `"Processing: ..."`, and disables the Deposit, Withdraw, Refresh, History, and Concurrency Test buttons to prevent duplicate submissions. When the task finishes, controls are re-enabled and a clear `"Successful"` or `"Failed"` status message is displayed.

---

## 6. Database Integrity, JDBC Safety & Overdraft Prevention

### JDBC Best Practices (`PreparedStatement`, `try-with-resources`, `BigDecimal`, SHA-256)
* **SQL Injection Prevention:** All queries across `AccountDao`, `TransactionDao`, and `AtmService` use `PreparedStatement` with `?` parameter placeholders rather than string concatenation.
* **Automatic Resource Cleanup:** Every `Connection`, `PreparedStatement`, and `ResultSet` is managed with `try-with-resources`, ensuring resources close automatically even when a `SQLException` occurs.
* **Exact Monetary Math:** All balances and transaction amounts use `java.math.BigDecimal` mapped to MySQL `DECIMAL(12,2)` instead of `float` or `double`. `AtmService.validate(...)` enforces amounts strictly greater than zero, at most 2 decimal places, and precision ≤ 12.
* **PIN Security:** PINs are stored as SHA-256 digests (`SHA2(pin, 256)`) and verified via `PinHasher.sha256(pin)`; plaintext PINs are never stored in MySQL or exposed in `Account` or the UI.

### Atomic Transactions (`commit` and `rollback`)
Every deposit or withdrawal updates two tables: `accounts.balance` and `transactions`. If these two SQL statements ran with auto-commit enabled and an error occurred between them, the account balance could change without a matching history record (or vice versa).

Inside `AtmService.process(...)`, auto-commit is disabled (`c.setAutoCommit(false)`) so both writes execute as a single atomic unit of work:
1. Lock and read the current balance from `accounts`.
2. Verify the account exists and, for withdrawals, confirm sufficient funds are available.
3. Execute `UPDATE accounts SET balance=? WHERE account_id=?`.
4. Execute `INSERT INTO transactions(account_id, transaction_type, amount, balance_after) VALUES(?,?,?,?)`.
5. Call `c.commit()` only after every step succeeds; if any `SQLException` or `RuntimeException` occurs, call `c.rollback()` in the `catch` block (attaching any rollback failure via `ex.addSuppressed(rollback)`).

### Why Checking the Balance in Java Alone Fails Under Concurrency
Checking the balance in Java before updating the database without row locking creates a race condition (time-of-check to time-of-use). For example, if Account `1001-2001` starts at `$500.00` and two ATM sessions simultaneously request `$300.00` withdrawals (`$600.00` combined):
* Without locking, both threads can read `$500.00` before either saves its update.
* Both evaluate `$500.00 >= $300.00` as true in Java.
* Thread 1 writes `$200.00`, and Thread 2 either overwrites it with `$200.00` (a lost update where `$600.00` was dispensed for a `$300.00` deduction) or pushes the balance negative (`-$100.00`).

### How Row Locking (`SELECT ... FOR UPDATE`) Prevents Overdrafts
`AtmService.process(...)` executes `SELECT balance FROM accounts WHERE account_id=? FOR UPDATE` inside the active transaction. In MySQL InnoDB, `FOR UPDATE` acquires an exclusive row-level write lock on that specific account row until `commit()` or `rollback()`:

* **Thread 1 acquires the lock first:** Reads `$500.00`, validates `$500.00 >= $300.00`, updates the balance to `$200.00`, inserts the `WITHDRAWAL` history record, and commits—releasing the lock.
* **Thread 2 blocks on `FOR UPDATE`:** Waits until Thread 1 commits, then reads the updated balance of `$200.00` instead of stale data.
* **Overdraft prevented:** Thread 2 evaluates `current.compareTo(amount) < 0` (`$200.00 < $300.00`), throws `SQLException("Insufficient funds. Available balance: $200.00")`, and rolls back.

---

## 7. Concurrency Test Verification

Clicking **Run Concurrent Withdrawal Test** on the dashboard verifies overdraft prevention live against the logged-in account:
1. Reads the current starting balance and computes 60% of that balance for each of two worker threads (120% combined, exceeding available funds).
2. Submits both withdrawals simultaneously via `AtmService.withdrawForConcurrencyDemo(...)`, which holds the row lock briefly so lock contention is guaranteed.
3. Confirms in both the results popup and the Eclipse Console that **exactly one worker succeeds**, **the second worker is rejected with insufficient funds**, only one `WITHDRAWAL` row is recorded in `transactions`, and the final balance remains strictly positive.
