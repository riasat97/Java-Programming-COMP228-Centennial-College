# Vehicle Service Booking System

**Student:** Riasat Raihan Noor  
**Course:** COMP228 — Java Programming (Centennial College)  
**Assessment:** Final Practical Exam – Fall 2026 (Section C)  
**Project Name:** `Final_Fall2026_RiasatN`  
**Tech Stack:** JDK 25 (Compiler Compliance 25) • JavaFX SDK 25 • MySQL 8+ • JDBC (MySQL Connector/J) • Eclipse IDE (Non-Maven / Non-Gradle)
<img width="1917" height="1078" alt="image" src="https://github.com/user-attachments/assets/6871e9da-587f-4f92-9bc2-a96c2447381d" />

---

## 1. Project Overview

The **Vehicle Service Booking System** is a JavaFX desktop application built for a vehicle service centre advisor to manage customer service appointments. Advisors can record customer and vehicle details, choose a service type, pick an appointment date and time, persist bookings to a MySQL database, and view all saved appointments in real time without freezing the user interface.

This project demonstrates:
* **Layered Object-Oriented Design** using 4 packages (`application`, `model`, `dao`, `service`) and 3 core domain entities (`Customer`, `Vehicle`, `Appointment`).
* **Model-Level Validation & Exception Handling** to ensure invalid data cannot be initialized or persisted.
* **Safe JDBC Persistence** using `PreparedStatement`, `try-with-resources`, `java.sql.Date` conversion, and externalized credentials (`db.properties`).
* **Responsive Multithreading** using separate `Runnable` worker classes started via `Thread.start()` and thread-safe JavaFX updates via `Platform.runLater()`.

---

## 2. Project Structure & Architecture

```text
Final_Fall2026_RiasatN/
├── .gitignore                   # Excludes bin/, *.class, and local db.properties
├── README.md                    # Project documentation and setup guide
├── db.properties.example        # Safe credential template committed to Git
├── db.properties                # Local database credentials (ignored by Git)
├── database/
│   └── vehicle_service_db.sql   # Schema, table creation, seed inserts, and SELECT queries
└── src/
    ├── module-info.java         # Java module configuration (JavaFX + java.sql)
    ├── application/
    │   ├── Main.java            # Convenience launcher delegating to VehicleServiceApp
    │   ├── VehicleServiceApp.java # Main JavaFX UI (BorderPane, GridPane, TableView, events)
    │   └── application.css      # Styling for header, cards, and action buttons
    ├── com/rn/finalexam/model/
    │   ├── Customer.java        # Entity #1: customerId, customerName, phoneNumber + validation
    │   ├── Vehicle.java         # Entity #2: customerId, vehicleRegistration, vehicleModel + validation
    │   └── Appointment.java     # Entity #3: binds Customer & Vehicle + service, date, time + validation
    ├── com/rn/finalexam/dao/
    │   ├── DatabaseConnection.java # Reads JDBC URL/user/password from db.properties or env vars
    │   └── ServiceBookingDao.java  # PreparedStatement INSERT & SELECT with try-with-resources
    └── com/rn/finalexam/service/
        ├── BookServiceTask.java    # Runnable worker for background INSERT + table refresh
        └── ViewBookingsTask.java   # Runnable worker for background SELECT
```

---

## 3. User Interface & Layout Design

The JavaFX interface in `VehicleServiceApp.java` uses **`BorderPane`** as the main application layout and **`GridPane`** for the booking form:

* **Top (`VBox` Header):** Application title banner and subtitle.
* **Left (`GridPane` inside a Card `VBox`):**
  * `Customer ID` (`TextField`)
  * `Customer Name` (`TextField`)
  * `Phone Number` (`TextField`)
  * `Vehicle Registration` (`TextField`)
  * `Vehicle Make & Model` (`TextField`)
  * `Service Type` (`ComboBox`: *Oil Change*, *Tire Service*, *Brake Inspection*, *General Maintenance*)
  * `Appointment Date` (`DatePicker`, defaults to today)
  * `Appointment Time` (Editable `ComboBox` with standard slots `09:00`–`16:00`)
  * Action buttons: **Book Service** and **View Bookings** wired via `setOnAction()`
* **Center (`TableView<Appointment>`):** Displays all saved bookings (`ID`, `Customer ID`, `Customer Name`, `Phone`, `Vehicle Reg`, `Make & Model`, `Service Type`, `Date`, `Time`) ordered newest-first.
* **Bottom (`HBox` Status Bar):** Houses a `ProgressIndicator` (visible during background DB work) and a color-coded status `Label` for validation, success, and error feedback.

---

## 4. Database Design & JDBC Implementation

### Schema (`vehicle_service_db.service_booking`)

| Column | SQL Type | Constraints / Purpose |
| :--- | :--- | :--- |
| `booking_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` |
| `customer_id` | `VARCHAR(20)` | `NOT NULL` — Customer identifier |
| `customer_name` | `VARCHAR(100)` | `NOT NULL` — Customer full name |
| `phone_number` | `VARCHAR(20)` | `NOT NULL` — Contact number (validated 10–15 digits) |
| `vehicle_registration` | `VARCHAR(20)` | `NOT NULL` — License plate / registration |
| `vehicle_model` | `VARCHAR(100)` | `NOT NULL` — Vehicle make and model |
| `service_type` | `VARCHAR(50)` | `NOT NULL` — Selected service category |
| `appointment_date` | `DATE` | `NOT NULL` — Scheduled appointment date |
| `appointment_time` | `VARCHAR(10)` | `NOT NULL` — Scheduled time (`HH:mm`) |

### JDBC Best Practices Applied
* **Parameterized Queries:** Both `insertAppointment()` and `findAllAppointments()` in `ServiceBookingDao.java` use `PreparedStatement` with `?` placeholders—no user input is ever concatenated into SQL strings.
* **Automatic Resource Management:** `Connection`, `PreparedStatement`, and `ResultSet` are declared inside `try-with-resources` blocks so resources close automatically even when exceptions occur.
* **Date Conversion & Ordering:** Java `LocalDate` is explicitly converted via `java.sql.Date.valueOf(...)` on `INSERT` and restored via `sqlDate.toLocalDate()` on `SELECT`. Records are fetched using `ORDER BY booking_id DESC` so newly booked appointments appear at the top of the `TableView`.
* **Credential Security:** Database credentials are never hardcoded or committed to Git. `DatabaseConnection.java` reads from a local `db.properties` file (excluded by `.gitignore`) with an environment variable fallback (`VEHICLE_DB_URL`, `VEHICLE_DB_USER`, `VEHICLE_DB_PASSWORD`).

---

## 5. Multithreading & UI Responsiveness

To keep the JavaFX Application Thread responsive during database I/O:
1. **Separate `Runnable` Classes:** `BookServiceTask` (handles `INSERT` + refresh) and `ViewBookingsTask` (handles `SELECT`) each implement `java.lang.Runnable`.
2. **Proper Thread Execution:** Both tasks are launched using `new Thread(task, ...).start()`—never by calling `run()` directly—ensuring database operations execute on background daemon threads.
3. **Busy State Protection:** Action buttons are disabled and the `ProgressIndicator` is displayed while a background thread is active, preventing duplicate submissions.
4. **Thread-Safe UI Updates:** All updates to `bookingsTable`, `statusLabel`, and button states are dispatched back onto the JavaFX Application Thread using `Platform.runLater(...)`.

---

## 6. Input Validation & Exception Handling

Validation is enforced directly inside the **model classes** (`Customer`, `Vehicle`, `Appointment`) upon object initialization so invalid entities cannot be constructed:

| Field / Scenario | Validation Rule / Handling |
| :--- | :--- |
| **Required Fields** | Rejects null or blank values for all 8 fields and enforces column max lengths. |
| **Phone Number** | Requires 10–15 numeric digits; allows standard formatting (`+`, `-`, spaces, parentheses). |
| **Vehicle Registration** | Normalizes to uppercase; requires 2–20 alphanumeric characters (spaces/hyphens allowed). |
| **Appointment Date** | Rejects missing dates, malformed text (`DateTimeParseException`), and dates earlier than `LocalDate.now()` for new bookings. |
| **Appointment Time** | Enforces strict 24-hour `HH:mm` format (`00:00`–`23:59`). |
| **Database & Runtime Errors** | Catches `SQLException` (printing stack traces for diagnostics), `IOException`, `IllegalArgumentException`, and unexpected `Exception`s, displaying clear red status messages without crashing the application. |

---

## 7. Setup & Run Instructions (Eclipse — Non-Maven / Non-Gradle)

### Step 1: Initialize the MySQL Database
1. Open **MySQL Workbench** and connect to your local MySQL 8+ server (`localhost:3306`).
2. Open and execute `database/vehicle_service_db.sql`.
3. Verify that `vehicle_service_db.service_booking` is created and populated with 3 sample appointments.

### Step 2: Configure Local Database Credentials
1. In the project root (`Final_Fall2026_RiasatN/`), copy `db.properties.example` and rename the copy to **`db.properties`**.
2. Edit `db.properties` with your local MySQL credentials:
   ```properties
   db.url=jdbc:mysql://localhost:3306/vehicle_service_db
   db.user=root
   db.password=YOUR_LOCAL_MYSQL_PASSWORD
   ```
   *(Note: `db.properties` is listed in `.gitignore` and will not be uploaded to GitHub.)*

### Step 3: Configure Eclipse Build Path & Compiler
1. Open `Final_Fall2026_RiasatN` in Eclipse IDE.
2. Right-click the project → **Properties → Java Compiler**:
   * Confirm **JDK 25** and **Compiler compliance level 25** are selected.
3. Right-click the project → **Properties → Java Build Path → Libraries**:
   * Under **Modulepath**, add all `.jar` files from your **JavaFX SDK 25 `lib`** directory.
   * Under **Classpath**, add **`mysql-connector-j-x.x.x.jar`**.
4. Click **Apply and Close**.

### Step 4: Run the Application
1. Right-click `src/application/VehicleServiceApp.java` (or `src/application/Main.java`) → **Run As → Java Application**.
2. If Eclipse reports missing JavaFX runtime components, open **Run As → Run Configurations → Arguments → VM arguments** and add:
   ```text
   --module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml
   ```

---

## 8. Testing & Verification Checklist

| Test Case | Action | Expected Result |
| :--- | :--- | :--- |
| **View Existing Bookings** | Click **View Bookings** | Loads the 3 seed records from MySQL in descending `booking_id` order (`3, 2, 1`). |
| **Blank Field Check** | Leave any field empty and click **Book Service** | Red validation error appears; no database insert occurs. |
| **Invalid Phone / Plate** | Enter `123` for phone or `@@@` for registration | Rejected by `Customer` / `Vehicle` model validation with a clear message. |
| **Past Date Check** | Select yesterday's date in `DatePicker` | Rejected by `Appointment` model validation (`Appointment Date cannot be earlier than today`). |
| **Invalid Time Check** | Type `25:99` in Appointment Time | Rejected with 24-hour `HH:mm` format error. |
| **Valid Booking Insert** | Enter valid customer, vehicle, service, today/future date, and `10:00`; click **Book Service** | Inserts row in background thread, clears form, displays green confirmation (`Booking #4 saved`), and shows new row at top of `TableView`. |
| **Database Offline Test** | Stop MySQL service and click **View Bookings** | Displays friendly connection error in status bar; UI remains responsive and does not crash. |
