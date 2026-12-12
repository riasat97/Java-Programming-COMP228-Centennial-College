package application;

import java.util.Hashtable;
import java.util.Locale;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * COMP228 - Week 13 Lab Work: JavaFX Lotto Number Generator
 * Maximum: five successfully saved runs per application session.
 */
public class LottoApplication extends Application {

    // ==================== [3A. HASHTABLE & 5-RUN SESSION LIMIT] ====================
    private static final int MAX_RUNS_PER_SESSION = 5;

    private final SecureLottoGenerator generator = new SecureLottoGenerator();
    private final LottoResultDao dao = new LottoResultDao();

    // Required collection: key = database run ID, value = generated numbers.
    private final Hashtable<Integer, String> runResults = new Hashtable<>();

    private int completedRuns = 0;
    private int runsInProgress = 0;
    // ===============================================================================

    private Spinner<Integer> minimumSpinner;
    private Spinner<Integer> maximumSpinner;
    private Spinner<Integer> quantitySpinner;
    private Button generateButton;
    private Label latestResultLabel;
    private Label statusLabel;
    private Label runCountLabel;
    private ListView<String> historyList;
    private final ObservableList<String> historyItems = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        stage.setTitle("JavaFX Lotto Number Generator");

        minimumSpinner = createSpinner(0, 0, 100);
        maximumSpinner = createSpinner(100, 0, 100);
        quantitySpinner = createSpinner(6, 1, 101);

        // Header
        Label title = new Label("Quick Pick Lotto Number Generator");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Range: 0–100  |  SecureRandom  |  Background Thread  |  Hashtable & JDBC");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #dceeff;");

        runCountLabel = new Label("Completed Runs: 0 / " + MAX_RUNS_PER_SESSION);
        runCountLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #ffeb3b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, new VBox(3, title, subtitle), spacer, runCountLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");

        // Input Form
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(12);
        form.add(boldLabel("Minimum Number (0–100):"), 0, 0);
        form.add(minimumSpinner, 1, 0);
        form.add(boldLabel("Maximum Number (0–100):"), 0, 1);
        form.add(maximumSpinner, 1, 1);
        form.add(boldLabel("Quantity of Balls:"), 0, 2);
        form.add(quantitySpinner, 1, 2);

        ColumnConstraints col0 = new ColumnConstraints(175);
        ColumnConstraints col1 = new ColumnConstraints(220);
        col1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(col0, col1);

        generateButton = new Button("Generate Lotto Numbers");
        generateButton.setDefaultButton(true);
        generateButton.setPrefHeight(36);
        generateButton.getStyleClass().add("generate-btn");
        generateButton.setOnAction(e -> handleGenerate());

        // Latest Result
        Label latestHeading = new Label("Latest Result:");
        latestHeading.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #444444;");

        latestResultLabel = new Label("No draw completed yet.");
        latestResultLabel.setWrapText(true);
        latestResultLabel.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #163a5f;");

        VBox latestBox = new VBox(5, latestHeading, latestResultLabel);
        latestBox.getStyleClass().add("latest-box");

        // Run History ListView
        Label historyHeading = new Label("Run History (Stored in Hashtable<Integer, String>):");
        historyHeading.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold;");

        historyList = new ListView<>(historyItems);
        historyList.setPlaceholder(new Label("Completed draws for this session (up to 5 runs) will appear here."));
        historyList.setPrefHeight(175);
        VBox.setVgrow(historyList, Priority.ALWAYS);

        VBox card = new VBox(14,
                form,
                generateButton,
                new Separator(),
                latestBox,
                historyHeading,
                historyList);
        card.getStyleClass().add("card-pane");
        VBox.setVgrow(card, Priority.ALWAYS);

        VBox center = new VBox(card);
        center.setPadding(new Insets(16));
        VBox.setVgrow(center, Priority.ALWAYS);

        // Status Bar
        statusLabel = new Label("Enter Minimum, Maximum, and Quantity, then click Generate Lotto Numbers.");
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #163a5f; -fx-font-weight: bold;");

        HBox statusBar = new HBox(statusLabel);
        statusBar.setPadding(new Insets(10, 20, 10, 20));
        statusBar.setStyle("-fx-background-color: #e9ecef; "
                         + "-fx-border-color: #ced4da transparent transparent transparent;");

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(center);
        root.setBottom(statusBar);

        Scene scene = new Scene(root, 680, 580);
        var css = getClass().getResource("application.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setScene(scene);
        stage.show();
    }

    private Spinner<Integer> createSpinner(int initialValue, int min, int max) {
        SpinnerValueFactory<Integer> factory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, initialValue);
        Spinner<Integer> spinner = new Spinner<>(factory);
        spinner.setEditable(true);
        spinner.setMaxWidth(Double.MAX_VALUE);
        return spinner;
    }

    private void handleGenerate() {
        // ==================== [3B. 5-RUN LIMIT CHECK & THREAD START] ====================
        if (completedRuns >= MAX_RUNS_PER_SESSION) {
            setStatus("Limit reached: Maximum of " + MAX_RUNS_PER_SESSION
                    + " completed runs allowed per session. Restart the application for a new session.",
                    "#b00020");
            return;
        }

        if (runsInProgress > 0 || (completedRuns + runsInProgress) >= MAX_RUNS_PER_SESSION) {
            setStatus("A draw is already in progress. Please wait for it to finish.", "#163a5f");
            return;
        }

        Integer minimum = parseSpinnerInput(minimumSpinner, "Minimum Number");
        if (minimum == null) return;

        Integer maximum = parseSpinnerInput(maximumSpinner, "Maximum Number");
        if (maximum == null) return;

        Integer quantity = parseSpinnerInput(quantitySpinner, "Quantity of Balls");
        if (quantity == null) return;

        try {
            generator.validate(minimum, maximum, quantity);
        } catch (IllegalArgumentException ex) {
            setStatus("Validation Error: " + ex.getMessage(), "#b00020");
            return;
        }

        runsInProgress++;
        generateButton.setDisable(true);
        setStatus("Processing: Generating unique numbers and saving to lotto_db...", "#163a5f");

        LottoDrawTask task = new LottoDrawTask(
                minimum,
                maximum,
                quantity,
                generator,
                dao,
                this::handleSuccess,
                this::handleFailure,
                this::handleFinished
        );

        Thread worker = new Thread(task, "LottoDrawThread-" + (completedRuns + 1));
        worker.setDaemon(true);
        worker.start();
        // ================================================================================
    }

    // ==================== [3C. STORING & READING FROM HASHTABLE] ====================
    private void handleSuccess(LottoResult result) {
        completedRuns++;

        // Store completed result in Hashtable using database run_id as key
        runResults.put(result.getRunId(), result.getFormattedNumbers());
        String storedNumbers = runResults.get(result.getRunId());

        latestResultLabel.setText(storedNumbers);
        runCountLabel.setText("Completed Runs: " + completedRuns + " / " + MAX_RUNS_PER_SESSION);

        historyItems.add("Run " + completedRuns
                + " (DB ID #" + result.getRunId()
                + " | Range " + result.getMinimumNumber() + "–" + result.getMaximumNumber() + "): "
                + storedNumbers);

        String message = "Saved to MySQL (run_id=" + result.getRunId() + ") and stored in Hashtable.";
        if (completedRuns >= MAX_RUNS_PER_SESSION) {
            message += " Maximum of " + MAX_RUNS_PER_SESSION + " session runs reached.";
        }
        setStatus(message, "#167545");

        System.out.println("Run " + completedRuns + " saved -> Hashtable["
                + result.getRunId() + "] = \"" + storedNumbers + "\"");
    }
    // ================================================================================

    private void handleFailure(String rawMessage) {
        // Run is NOT counted because database save failed
        String lower = rawMessage.toLowerCase(Locale.ROOT);
        String friendly;
        if (lower.contains("communications link failure") || lower.contains("connection refused")) {
            friendly = "Database connection failed. Ensure MySQL is running and lotto_db exists.";
        } else {
            friendly = "Failed to complete draw: " + rawMessage;
        }
        setStatus(friendly, "#b00020");
    }

    private void handleFinished() {
        runsInProgress = Math.max(0, runsInProgress - 1);
        generateButton.setDisable(false);
    }

    private Integer parseSpinnerInput(Spinner<Integer> spinner, String fieldName) {
        String text = spinner.getEditor().getText();
        if (text == null || text.trim().isEmpty()) {
            setStatus("Validation Error: " + fieldName + " cannot be blank.", "#b00020");
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            setStatus("Validation Error: " + fieldName + " must be a whole number.", "#b00020");
            return null;
        }
    }

    private void setStatus(String message, String colorHex) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-weight: bold;");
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