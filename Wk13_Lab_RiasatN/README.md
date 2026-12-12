# WK13 LAB — JavaFX Lotto Number Generator

**Student:** Riasat Raihan Noor  
**Course:** COMP228 — Java Programming (Week 13 Lab Work)  
**Project Name:** `JavaFX Lotto Number Generator`  
**Environment:** Java 21, JavaFX SDK 21, MySQL 8+, MySQL Connector/J, Eclipse IDE
<img width="1917" height="1077" alt="image" src="https://github.com/user-attachments/assets/33bae5ec-2689-43e4-a295-6792f623eecb" />
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/bbbee54e-b98f-4bdb-9bf5-92cc814679bd" />

---

## 1. Overview

A desktop quick-pick lottery simulator built with **JavaFX**, **`java.security.SecureRandom`**, background **`Thread` / `Runnable`** execution, **`Platform.runLater()`**, **`java.util.Hashtable<Integer, String>`**, and **MySQL JDBC** (`PreparedStatement` with `try-with-resources`).

Each draw generates unique random numbers within the inclusive range `0–100`, sorts them in ascending order, saves the completed draw to MySQL (`lotto_db.lotto_results`), stores the result in a `Hashtable<Integer, String>`, and enforces a maximum of **5 completed runs per application session**.

---

## 2. Project Structure

```text
Lab6_RiasatRaihanNoor/
├── README.md
├── database/
│   └── lotto_db.sql
└── src/
    ├── module-info.java
    └── application/
        ├── Main.java
        ├── LottoApplication.java
        ├── LottoDrawTask.java
        ├── SecureLottoGenerator.java
        ├── LottoResult.java
        ├── LottoResultDao.java
        ├── DatabaseConnection.java
        └── application.css
```

| File | Responsibility |
| :--- | :--- |
| `LottoApplication.java` | Main JavaFX UI (`Spinner<Integer>` inputs, Latest Result, `ListView` Run History, Status Bar), input parsing, 5-run session limit, `Hashtable<Integer, String>` storage, and background `Thread` launch |
| `Main.java` | Convenience entry point delegating to `LottoApplication.main(args)` |
| `LottoDrawTask.java` | `Runnable` background worker that generates numbers, persists to MySQL, and dispatches UI callbacks via `Platform.runLater()` |
| `SecureLottoGenerator.java` | Validates `0–100` range and quantity constraints; generates unique ascending numbers using `java.security.SecureRandom` and `Collections.shuffle` |
| `LottoResult.java` | Immutable model representing a saved draw (`runId`, `minimumNumber`, `maximumNumber`, `quantity`, `numbers`, `createdAt`, `getFormattedNumbers()`) |
| `LottoResultDao.java` | Inserts completed draws into `lotto_results` using `PreparedStatement`, `Statement.RETURN_GENERATED_KEYS`, and `try-with-resources` |
| `DatabaseConnection.java` | Centralizes JDBC connection settings for `jdbc:mysql://localhost:3306/lotto_db` |
| `application.css` | Stylesheet for the JavaFX header, card container, buttons, and latest-result panel |
| `database/lotto_db.sql` | SQL script creating `lotto_db` and the `lotto_results` table |

---

## 3. Key Features Implemented

* **Input Validation:** Rejects blank inputs, non-numeric entries, values outside `0–100`, `minimum > maximum`, zero or negative quantity, and quantities exceeding available unique values (`maximum - minimum + 1`).
* **Secure Random Generation:** Uses `java.security.SecureRandom` (never `java.util.Random` or `Math.random()`) to guarantee unique values within each draw, displayed in ascending comma-separated order.
* **Non-Blocking Multithreading:** Runs number generation and JDBC insertion off the JavaFX Application Thread via `LottoDrawTask implements Runnable` executed by a daemon `Thread`. All UI updates execute safely on the JavaFX Application Thread through `Platform.runLater()`.
* **Five-Run Session Limit:** Tracks completed runs (`MAX_RUNS_PER_SESSION = 5`), counts a run only after the MySQL insert succeeds, and blocks a 6th draw with a clear status message until the application is restarted.
* **Hashtable History:** Explicitly uses `java.util.Hashtable<Integer, String>` (`runResults`), storing the database `run_id` as the key and the comma-separated numbers as the value, and displays completed draws in the `ListView`.
* **MySQL Persistence:** Saves every draw via `PreparedStatement` inside `try-with-resources` and reports database errors cleanly without crashing the UI.

---

## 4. Database Schema (`lotto_db.lotto_results`)

| Column | SQL Type | Purpose |
| :--- | :--- | :--- |
| `run_id` | `INT AUTO_INCREMENT PRIMARY KEY` | Unique database ID for each saved draw |
| `minimum_number` | `INT NOT NULL` | Selected minimum value (`0–100`) |
| `maximum_number` | `INT NOT NULL` | Selected maximum value (`0–100`) |
| `quantity` | `INT NOT NULL` | Number of unique balls generated |
| `generated_numbers` | `VARCHAR(500) NOT NULL` | Ascending comma-separated draw result |
| `created_at` | `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` | Timestamp when the draw was saved |

---

## 5. Setup & Run Instructions

### Step 1: Set Up MySQL
1. Open **MySQL Workbench** and connect to your local MySQL 8+ server (`localhost:3306`).
2. Run `database/lotto_db.sql` to create `lotto_db` and `lotto_results`.
3. Update `DB_USER` and `DB_PASSWORD` in `src/application/DatabaseConnection.java` if your local credentials differ from `root` / `root`.

### Step 2: Configure & Run in Eclipse
1. Open the project in Eclipse IDE.
2. Go to **Project Properties → Java Build Path → Libraries**:
   * Add the **JavaFX SDK `lib` JARs** to the **Modulepath**.
   * Add **`mysql-connector-j-x.x.x.jar`** to the **Classpath**.
3. Right-click `src/application/LottoApplication.java` (or `Main.java`) → **Run As → Java Application**.
   * If JavaFX runtime components are not auto-detected, add the following to **Run Configurations → Arguments → VM arguments**:
     ```text
     --module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml
     ```

---

## 6. Verification Checklist

1. Enter invalid values (blank, non-numeric, `101`, `min > max`, `quantity = 0`, or quantity exceeding range size) and confirm validation errors appear without incrementing the run counter.
2. Execute 5 valid draws (e.g., `0` to `100`, quantity `6`) and verify ascending unique results appear in **Latest Result** and **Run History**.
3. Attempt a 6th draw and confirm the session-limit message prevents execution.
4. Run `SELECT * FROM lotto_results;` in MySQL Workbench to confirm all 5 draws persisted accurately.
