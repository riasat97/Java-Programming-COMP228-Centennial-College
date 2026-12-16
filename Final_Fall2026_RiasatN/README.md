# Vehicle Service Booking System

**Student:** Riasat Raihan Noor  
**Course:** COMP228 — Java Programming (Final Practical Exam – Fall 2026, Section C)  
**Project Name:** `Final_Fall2026_RiasatN`  
**Environment:** JDK 25 (Compiler Compliance 25), JavaFX SDK 25, MySQL 8+, MySQL Connector/J, Eclipse IDE (Non-Maven / Non-Gradle)

---

## 1. Architecture (4-Package Layered Design)

| Package | Files | Responsibility |
| :--- | :--- | :--- |
| `application` | `Main.java`, `VehicleServiceApp.java`, `application.css` | JavaFX UI (`BorderPane` root, `GridPane` booking form, `TableView`, status bar) and `setOnAction()` handlers |
| `com.rn.finalexam.model` | `Customer.java`, `Vehicle.java`, `Appointment.java` | Three core entity models with getters, setters, and model-level validation on initialization |
| `com.rn.finalexam.dao` | `DatabaseConnection.java`, `ServiceBookingDao.java` | JDBC connection loader (`db.properties`) and `PreparedStatement` `INSERT`/`SELECT` with `try-with-resources`, `Date.valueOf(...)`, and `ORDER BY booking_id DESC` |
| `com.rn.finalexam.service` | `BookServiceTask.java`, `ViewBookingsTask.java` | Separate `Runnable` classes executed via `Thread.start()` with `Platform.runLater()` UI updates |

---

## 2. Setup & Run Instructions

1. **Create Database:** Execute `database/vehicle_service_db.sql` in MySQL Workbench to create `vehicle_service_db`, `service_booking`, and sample records.
2. **Configure Local Credentials:** Copy `db.properties.example` to `db.properties` in the project root and enter your local MySQL username and password (`db.properties` is excluded by `.gitignore`).
3. **Configure Eclipse (Manual — No Maven/Gradle):**
   * Set **Project Properties → Java Compiler** to **JDK 25 / compliance level 25**.
   * In **Java Build Path → Libraries**, add **JavaFX SDK 25 `lib` JARs** to **Modulepath** and **`mysql-connector-j`** JAR to **Classpath**.
4. **Run:** Right-click `src/application/VehicleServiceApp.java` (or `Main.java`) → **Run As → Java Application**.
   * If JavaFX VM arguments are needed:
     ```text
     --module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml
     ```