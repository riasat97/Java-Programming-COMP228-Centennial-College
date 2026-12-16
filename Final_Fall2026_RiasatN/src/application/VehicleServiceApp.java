package application;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import com.rn.finalexam.dao.ServiceBookingDao;
import com.rn.finalexam.model.Appointment;
import com.rn.finalexam.model.Customer;
import com.rn.finalexam.model.Vehicle;
import com.rn.finalexam.service.BookServiceTask;
import com.rn.finalexam.service.ViewBookingsTask;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * COMP228 Final Practical Exam (Fall 2026 - Section C)
 * Application: Vehicle Service Booking System
 * Project: Final_Fall2026_RiasatN
 */
public class VehicleServiceApp extends Application {

    private final ServiceBookingDao dao = new ServiceBookingDao();

    private TextField customerIdField;
    private TextField customerNameField;
    private TextField phoneField;
    private TextField registrationField;
    private TextField modelField;
    private ComboBox<String> serviceTypeBox;
    private DatePicker appointmentDatePicker;
    private ComboBox<String> appointmentTimeBox;

    private Button bookButton;
    private Button viewButton;
    private TableView<Appointment> bookingsTable;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Vehicle Service Booking System");

        // TOP: Header Banner
        Label title = new Label("Vehicle Service Booking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Service Advisor Portal  |  JavaFX • JDBC • Runnable Multithreading");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #dceeff;");

        VBox header = new VBox(3, title, subtitle);
        header.getStyleClass().add("header-bar");

        // LEFT: Booking Form arranged with GridPane
        Label formHeading = new Label("New Service Appointment");
        formHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        customerIdField = new TextField();
        customerIdField.setPromptText("e.g., CUST-104");

        customerNameField = new TextField();
        customerNameField.setPromptText("e.g., Alex Rivera");

        phoneField = new TextField();
        phoneField.setPromptText("e.g., 416-555-0192");

        registrationField = new TextField();
        registrationField.setPromptText("e.g., ABCD-123");

        modelField = new TextField();
        modelField.setPromptText("e.g., 2022 Hyundai Elantra");

        serviceTypeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Oil Change",
                "Tire Service",
                "Brake Inspection",
                "General Maintenance"
        ));
        serviceTypeBox.setPromptText("Select a service type");
        serviceTypeBox.setMaxWidth(Double.MAX_VALUE);

        appointmentDatePicker = new DatePicker(LocalDate.now());
        appointmentDatePicker.setPromptText("Select appointment date");
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        appointmentTimeBox = new ComboBox<>(FXCollections.observableArrayList(
                "09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00"
        ));
        appointmentTimeBox.setEditable(true);
        appointmentTimeBox.setValue("09:00");
        appointmentTimeBox.setPromptText("HH:mm (e.g., 09:00)");
        appointmentTimeBox.setMaxWidth(Double.MAX_VALUE);

        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(10);

        formGrid.add(boldLabel("Customer ID:"), 0, 0);
        formGrid.add(customerIdField, 1, 0);

        formGrid.add(boldLabel("Customer Name:"), 0, 1);
        formGrid.add(customerNameField, 1, 1);

        formGrid.add(boldLabel("Phone Number:"), 0, 2);
        formGrid.add(phoneField, 1, 2);

        formGrid.add(boldLabel("Vehicle Registration:"), 0, 3);
        formGrid.add(registrationField, 1, 3);

        formGrid.add(boldLabel("Vehicle Make & Model:"), 0, 4);
        formGrid.add(modelField, 1, 4);

        formGrid.add(boldLabel("Service Type:"), 0, 5);
        formGrid.add(serviceTypeBox, 1, 5);

        formGrid.add(boldLabel("Appointment Date:"), 0, 6);
        formGrid.add(appointmentDatePicker, 1, 6);

        formGrid.add(boldLabel("Appointment Time:"), 0, 7);
        formGrid.add(appointmentTimeBox, 1, 7);

        ColumnConstraints col0 = new ColumnConstraints(145);
        ColumnConstraints col1 = new ColumnConstraints(215);
        col1.setHgrow(Priority.ALWAYS);
        formGrid.getColumnConstraints().addAll(col0, col1);

        bookButton = new Button("Book Service");
        bookButton.setDefaultButton(true);
        bookButton.setMaxWidth(Double.MAX_VALUE);
        bookButton.getStyleClass().add("book-btn");
        HBox.setHgrow(bookButton, Priority.ALWAYS);

        viewButton = new Button("View Bookings");
        viewButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.getStyleClass().add("view-btn");
        HBox.setHgrow(viewButton, Priority.ALWAYS);

        HBox buttonRow = new HBox(10, bookButton, viewButton);

        VBox leftCard = new VBox(14, formHeading, formGrid, buttonRow);
        leftCard.setPrefWidth(395);
        leftCard.getStyleClass().add("card-pane");

        // CENTER: Saved Bookings TableView
        Label tableHeading = new Label("Saved Service Bookings (Most Recent First)");
        tableHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        bookingsTable = createBookingsTable();
        VBox.setVgrow(bookingsTable, Priority.ALWAYS);

        VBox centerCard = new VBox(12, tableHeading, bookingsTable);
        centerCard.getStyleClass().add("card-pane");
        VBox.setVgrow(centerCard, Priority.ALWAYS);

        // BOTTOM: Status Bar
        progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(20, 20);
        progressIndicator.setVisible(false);

        statusLabel = new Label("Ready. Enter booking details or click View Bookings.");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #163a5f; -fx-font-weight: bold;");

        HBox statusBar = new HBox(10, progressIndicator, statusLabel);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(10, 20, 10, 20));
        statusBar.setStyle("-fx-background-color: #e9ecef; "
                         + "-fx-border-color: #ced4da transparent transparent transparent;");

        // Event Handling via setOnAction()
        bookButton.setOnAction(e -> handleBookService());
        viewButton.setOnAction(e -> handleViewBookings());

        // Main Layout: BorderPane
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(leftCard);
        root.setCenter(centerCard);
        root.setBottom(statusBar);

        BorderPane.setMargin(leftCard, new Insets(16, 8, 16, 16));
        BorderPane.setMargin(centerCard, new Insets(16, 16, 16, 8));

        Scene scene = new Scene(root, 1180, 600);
        var css = getClass().getResource("application.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setScene(scene);
        stage.show();
    }

    @SuppressWarnings("unchecked")
    private TableView<Appointment> createBookingsTable() {
        TableView<Appointment> table = new TableView<>();
        table.setPlaceholder(new Label("Click 'View Bookings' or save a new booking to view records."));

        TableColumn<Appointment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getBookingId()).asObject());
        idCol.setPrefWidth(48);

        TableColumn<Appointment, String> custIdCol = new TableColumn<>("Customer ID");
        custIdCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomer().getCustomerId()));
        custIdCol.setPrefWidth(95);

        TableColumn<Appointment, String> nameCol = new TableColumn<>("Customer Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomer().getCustomerName()));
        nameCol.setPrefWidth(120);

        TableColumn<Appointment, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomer().getPhoneNumber()));
        phoneCol.setPrefWidth(105);

        TableColumn<Appointment, String> regCol = new TableColumn<>("Vehicle Reg");
        regCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVehicle().getVehicleRegistration()));
        regCol.setPrefWidth(95);

        TableColumn<Appointment, String> modelCol = new TableColumn<>("Make & Model");
        modelCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVehicle().getVehicleModel()));
        modelCol.setPrefWidth(135);

        TableColumn<Appointment, String> serviceCol = new TableColumn<>("Service Type");
        serviceCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getServiceType()));
        serviceCol.setPrefWidth(125);

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAppointmentDate() != null
                        ? d.getValue().getAppointmentDate().toString()
                        : ""));
        dateCol.setPrefWidth(90);

        TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAppointmentTime()));
        timeCol.setPrefWidth(65);

        table.getColumns().addAll(
                idCol, custIdCol, nameCol, phoneCol, regCol, modelCol, serviceCol, dateCol, timeCol);
        return table;
    }

    private void handleBookService() {
        try {
            LocalDate selectedDate = parseAppointmentDate();
            String selectedTime = appointmentTimeBox.getEditor().getText();

            // Model-level validation executes immediately when entities are initialized
            Customer customer = new Customer(
                    customerIdField.getText(),
                    customerNameField.getText(),
                    phoneField.getText()
            );
            Vehicle vehicle = new Vehicle(
                    customer.getCustomerId(),
                    registrationField.getText(),
                    modelField.getText()
            );
            Appointment appointment = new Appointment(
                    customer,
                    vehicle,
                    serviceTypeBox.getValue(),
                    selectedDate,
                    selectedTime
            );

            setBusy(true, "Saving service booking in background thread...");

            // Start separate Runnable via Thread.start() (never call run() directly)
            BookServiceTask task = new BookServiceTask(
                    appointment,
                    dao,
                    (newId, updatedBookings) -> {
                        bookingsTable.setItems(FXCollections.observableArrayList(updatedBookings));
                        clearForm();
                        setStatus("Success: Booking #" + newId + " saved to vehicle_service_db.", "#167545");
                    },
                    ex -> setStatus("Error: " + formatFriendlyError(ex), "#b00020"),
                    () -> setBusy(false, null)
            );

            Thread worker = new Thread(task, "BookService-Worker");
            worker.setDaemon(true);
            worker.start();

        } catch (DateTimeParseException ex) {
            setStatus("Validation Error: Invalid Appointment Date format. Select a valid date.", "#b00020");
        } catch (IllegalArgumentException ex) {
            setStatus("Validation Error: " + ex.getMessage(), "#b00020");
        } catch (Exception ex) {
            ex.printStackTrace();
            setStatus("Unexpected Error: " + formatFriendlyError(ex), "#b00020");
        }
    }

    private void handleViewBookings() {
        setBusy(true, "Retrieving saved bookings in background thread...");

        ViewBookingsTask task = new ViewBookingsTask(
                dao,
                bookings -> {
                    bookingsTable.setItems(FXCollections.observableArrayList(bookings));
                    setStatus("Loaded " + bookings.size() + " booking(s) (most recent first).", "#167545");
                },
                ex -> setStatus("Error: " + formatFriendlyError(ex), "#b00020"),
                () -> setBusy(false, null)
        );

        Thread worker = new Thread(task, "ViewBookings-Worker");
        worker.setDaemon(true);
        worker.start();
    }

    private LocalDate parseAppointmentDate() {
        String rawText = appointmentDatePicker.getEditor().getText();
        if (rawText == null || rawText.trim().isEmpty()) {
            return null;
        }
        LocalDate parsed = appointmentDatePicker.getConverter().fromString(rawText.trim());
        appointmentDatePicker.setValue(parsed);
        return parsed;
    }

    private void clearForm() {
        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        modelField.clear();
        serviceTypeBox.getSelectionModel().clearSelection();
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentTimeBox.setValue("09:00");
    }

    private void setBusy(boolean busy, String message) {
        bookButton.setDisable(busy);
        viewButton.setDisable(busy);
        progressIndicator.setVisible(busy);
        if (message != null) {
            setStatus(message, "#163a5f");
        }
    }

    private void setStatus(String message, String colorHex) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-weight: bold;");
    }

    private String formatFriendlyError(Exception ex) {
        if (ex instanceof SQLException) {
            String msg = ex.getMessage() == null ? "" : ex.getMessage();
            String lower = msg.toLowerCase(Locale.ROOT);
            if (lower.contains("communications link failure") || lower.contains("connection refused")) {
                return "Could not connect to MySQL. Please confirm MySQL is running.";
            }
            if (lower.contains("unknown database")) {
                return "Database 'vehicle_service_db' not found. Run database/vehicle_service_db.sql first.";
            }
            if (lower.contains("access denied")) {
                return "Database authentication failed. Check db.properties.";
            }
            return "Database error: " + msg;
        }
        return ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
    }

    private Label boldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    public static void main(String[] args) {
        launch(args);
    }
}