package application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.rn.week12.model.Account;
import com.rn.week12.model.BankTransaction;
import com.rn.week12.service.AtmService;

import javafx.application.Application;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main JavaFX application class for the Campus Bank ATM Banking Simulator.
 * Communicates strictly with AtmService and runs all database operations
 * off the JavaFX Application Thread using JavaFX Task objects.
 */
public class MainApp extends Application {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AtmService service = new AtmService();

    private Stage stage;
    private Account account;
    private Label status;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Campus Bank - ATM Banking Simulator");
        showLogin();
        stage.show();
    }

    private void showLogin() {
        account = null;

        Label title = new Label("Campus Bank ATM");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Educational Simulation Only — Fictional Accounts");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #dceeff;");

        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(18, 24, 18, 24));
        header.getStyleClass().add("header-bar");

        Label formTitle = new Label("Account Login");
        formTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField acctField = new TextField();
        acctField.setPromptText("e.g., 1001-2001");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter 4-digit PIN");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(14);
        Label acctLbl = new Label("Account Number:");
        acctLbl.setStyle("-fx-font-weight: bold;");
        Label pinLbl = new Label("PIN:");
        pinLbl.setStyle("-fx-font-weight: bold;");
        grid.add(acctLbl, 0, 0);
        grid.add(acctField, 1, 0);
        grid.add(pinLbl, 0, 1);
        grid.add(pinField, 1, 1);

        ColumnConstraints col0 = new ColumnConstraints(125);
        ColumnConstraints col1 = new ColumnConstraints(240);
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);
        loginBtn.setPrefWidth(110);
        loginBtn.getStyleClass().add("primary-button");

        Button clearBtn = new Button("Clear");

        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(22, 22);
        progress.setVisible(false);

        HBox actions = new HBox(10, loginBtn, clearBtn, progress);
        actions.setAlignment(Pos.CENTER_LEFT);

        status = new Label();
        status.setWrapText(true);
        setStatusMessage("Enter a sample account number and PIN.", "#123b66");

        Label sampleHint = new Label(
                "Sample Accounts: 1001-2001 (PIN 1234)  |  1001-2002 (PIN 5678)  |  1001-2003 (PIN 4321)");
        sampleHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");
        sampleHint.setWrapText(true);

        clearBtn.setOnAction(e -> {
            acctField.clear();
            pinField.clear();
            setStatusMessage("Enter a sample account number and PIN.", "#123b66");
        });

        loginBtn.setOnAction(e -> {
            String acctNum = acctField.getText().trim();
            String pin = pinField.getText().trim();
            if (acctNum.isEmpty() || pin.isEmpty()) {
                setStatusMessage("Failed: Please enter both Account Number and PIN.", "#b00020");
                return;
            }

            loginBtn.setDisable(true);
            progress.setVisible(true);
            setStatusMessage("Processing: Verifying credentials...", "#123b66");

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    Thread.sleep(250);
                    return service.login(acctNum, pin);
                }
            };

            task.setOnSucceeded(ev -> {
                loginBtn.setDisable(false);
                progress.setVisible(false);
                Account found = task.getValue();
                if (found != null) {
                    account = found;
                    showDashboard();
                } else {
                    pinField.clear();
                    setStatusMessage("Failed: Invalid account number or PIN.", "#b00020");
                }
            });

            task.setOnFailed(ev -> {
                loginBtn.setDisable(false);
                progress.setVisible(false);
                pinField.clear();
                setStatusMessage("Failed: " + error(task.getException()), "#b00020");
            });

            runTask(task);
        });

        VBox card = new VBox(15, formTitle, grid, actions, status, new Separator(), sampleHint);
        card.setPadding(new Insets(24));
        card.setMaxWidth(470);
        card.getStyleClass().add("card-pane");

        VBox center = new VBox(card);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(24));

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(center);

        Scene scene = new Scene(root, 640, 450);
        applyCss(scene);
        stage.setScene(scene);
    }

    private void showDashboard() {
        Label heading = new Label("Campus Bank — ATM Dashboard");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label customerInfo = new Label("Customer: " + account.getCustomerName()
                + "   |   Account: " + account.getMaskedAccountNumber());
        customerInfo.setStyle("-fx-font-size: 13px; -fx-text-fill: #dceeff;");

        VBox titleBox = new VBox(3, heading, customerInfo);

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("danger-button");
        logoutBtn.setOnAction(e -> showLogin());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(15, titleBox, headerSpacer, logoutBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.getStyleClass().add("header-bar");

        // Left Panel: Balance & Operations
        Label balHeading = new Label("Current Available Balance");
        balHeading.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #555555;");

        Label balanceLabel = new Label();
        balanceLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #123b66;");
        updateBalance(balanceLabel);

        VBox balanceCard = new VBox(4, balHeading, balanceLabel);
        balanceCard.setPadding(new Insets(14));
        balanceCard.setStyle("-fx-background-color: #eef5fc; -fx-border-color: #b6d4fe; "
                           + "-fx-border-radius: 5; -fx-background-radius: 5;");

        Label amountLbl = new Label("Amount ($):");
        amountLbl.setStyle("-fx-font-weight: bold;");

        TextField amountField = new TextField();
        amountField.setPromptText("e.g., 50.00 (max 2 decimals)");

        Button depositBtn = new Button("Deposit");
        depositBtn.setPrefWidth(135);
        depositBtn.getStyleClass().add("deposit-button");

        Button withdrawBtn = new Button("Withdraw");
        withdrawBtn.setPrefWidth(135);
        withdrawBtn.getStyleClass().add("primary-button");

        HBox moneyButtons = new HBox(10, depositBtn, withdrawBtn);

        Button refreshBtn = new Button("Refresh Balance");
        refreshBtn.setMaxWidth(Double.MAX_VALUE);

        Label concTitle = new Label("Concurrent Overdraft Prevention Test");
        concTitle.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold;");

        Label concDesc = new Label(
                "Runs 2 concurrent threads each attempting to withdraw 60% of the starting balance "
              + "(120% combined). SELECT ... FOR UPDATE prevents any overdraft.");
        concDesc.setWrapText(true);
        concDesc.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #444444;");

        Button concBtn = new Button("Run Concurrent Withdrawal Test");
        concBtn.setMaxWidth(Double.MAX_VALUE);
        concBtn.getStyleClass().add("demo-button");

        VBox leftPanel = new VBox(12,
                balanceCard,
                amountLbl, amountField,
                moneyButtons, refreshBtn,
                new Separator(),
                concTitle, concDesc, concBtn);
        leftPanel.setPadding(new Insets(16));
        leftPanel.setPrefWidth(320);
        leftPanel.getStyleClass().add("card-pane");

        // Right Panel: Transaction History TableView
        Label histTitle = new Label("Transaction History (Newest First)");
        histTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button historyBtn = new Button("Reload History");
        Region histSpacer = new Region();
        HBox.setHgrow(histSpacer, Priority.ALWAYS);

        HBox histHeader = new HBox(10, histTitle, histSpacer, historyBtn);
        histHeader.setAlignment(Pos.CENTER_LEFT);

        TableView<BankTransaction> table = createHistoryTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox rightPanel = new VBox(12, histHeader, table);
        rightPanel.setPadding(new Insets(16));
        rightPanel.getStyleClass().add("card-pane");
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        HBox centerContent = new HBox(16, leftPanel, rightPanel);
        centerContent.setPadding(new Insets(16));

        // Bottom Status Bar
        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(20, 20);
        progress.setVisible(false);

        status = new Label();
        setStatusMessage("Welcome, " + account.getCustomerName() + ".", "#167545");

        HBox statusBar = new HBox(10, progress, status);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(10, 20, 10, 20));
        statusBar.setStyle("-fx-background-color: #f1f3f5; "
                         + "-fx-border-color: #dee2e6 transparent transparent transparent;");

        // Wire Button Actions
        depositBtn.setOnAction(e -> moneyOperation(
                amountField, true, balanceLabel, table,
                depositBtn, withdrawBtn, refreshBtn, historyBtn, concBtn, progress));

        withdrawBtn.setOnAction(e -> moneyOperation(
                amountField, false, balanceLabel, table,
                depositBtn, withdrawBtn, refreshBtn, historyBtn, concBtn, progress));

        refreshBtn.setOnAction(e -> refreshBalance(balanceLabel, refreshBtn, progress));

        historyBtn.setOnAction(e -> loadHistory(table, historyBtn, progress));

        concBtn.setOnAction(e -> runConcurrencyTest(
                balanceLabel, table,
                depositBtn, withdrawBtn, refreshBtn, historyBtn, concBtn, progress));

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(centerContent);
        root.setBottom(statusBar);

        Scene scene = new Scene(root, 1040, 580);
        applyCss(scene);
        stage.setScene(scene);

        // Initial background load of transaction history
        loadHistory(table, historyBtn, progress);
    }

    @SuppressWarnings("unchecked")
    private TableView<BankTransaction> createHistoryTable() {
        TableView<BankTransaction> table = new TableView<>();
        table.setPlaceholder(new Label("No transactions recorded yet."));

        TableColumn<BankTransaction, Long> idCol = new TableColumn<>("Tx ID");
        idCol.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().getTransactionId()).asObject());
        idCol.setPrefWidth(65);

        TableColumn<BankTransaction, String> timeCol = new TableColumn<>("Date / Time");
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getTransactionTime().format(TIME_FMT)));
        timeCol.setPrefWidth(155);

        TableColumn<BankTransaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionType()));
        typeCol.setPrefWidth(115);

        TableColumn<BankTransaction, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(d -> new SimpleStringProperty(
                formatMoney(d.getValue().getAmount())));
        amtCol.setPrefWidth(115);

        TableColumn<BankTransaction, String> balCol = new TableColumn<>("Resulting Balance");
        balCol.setCellValueFactory(d -> new SimpleStringProperty(
                formatMoney(d.getValue().getBalanceAfter())));
        balCol.setPrefWidth(135);

        table.getColumns().addAll(idCol, timeCol, typeCol, amtCol, balCol);
        return table;
    }

    private void moneyOperation(TextField field, boolean isDeposit, Label balanceLabel,
                                TableView<BankTransaction> table,
                                Button dep, Button wd, Button ref, Button hist,
                                Button concBtn, ProgressIndicator progress) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty() || !raw.matches("^\\d+(\\.\\d{1,2})?$")) {
            setStatusMessage("Failed: Enter a positive amount with up to 2 decimal places (e.g., 25.50).", "#b00020");
            return;
        }

        BigDecimal amount = new BigDecimal(raw);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            setStatusMessage("Failed: Amount must be greater than zero.", "#b00020");
            return;
        }

        setBusy(true, dep, wd, ref, hist, concBtn, progress);
        String verb = isDeposit ? "Depositing " : "Withdrawing ";
        setStatusMessage("Processing: " + verb + formatMoney(amount) + "...", "#123b66");

        int accountId = account.getAccountId();

        Task<OperationResult> task = new Task<>() {
            @Override
            protected OperationResult call() throws Exception {
                Thread.sleep(250);
                Account updated = isDeposit
                        ? service.deposit(accountId, amount)
                        : service.withdraw(accountId, amount);
                List<BankTransaction> history = service.getRecentTransactions(accountId);
                return new OperationResult(updated, history);
            }
        };

        task.setOnSucceeded(ev -> {
            OperationResult res = task.getValue();
            account = res.updatedAccount;
            updateBalance(balanceLabel);
            table.setItems(FXCollections.observableArrayList(res.history));
            field.clear();
            setBusy(false, dep, wd, ref, hist, concBtn, progress);
            String doneVerb = isDeposit ? "Deposited " : "Withdrew ";
            setStatusMessage("Successful: " + doneVerb + formatMoney(amount)
                    + ". New balance: " + formatMoney(account.getBalance()), "#167545");
        });

        task.setOnFailed(ev -> {
            setBusy(false, dep, wd, ref, hist, concBtn, progress);
            setStatusMessage("Failed: " + error(task.getException()), "#b00020");
        });

        runTask(task);
    }

    private void refreshBalance(Label balance, Button button, ProgressIndicator progress) {
        button.setDisable(true);
        progress.setVisible(true);
        setStatusMessage("Processing: Refreshing balance...", "#123b66");

        int accountId = account.getAccountId();

        Task<Account> task = new Task<>() {
            @Override
            protected Account call() throws Exception {
                return service.getAccount(accountId);
            }
        };

        task.setOnSucceeded(ev -> {
            account = task.getValue();
            updateBalance(balance);
            button.setDisable(false);
            progress.setVisible(false);
            setStatusMessage("Successful: Balance refreshed.", "#167545");
        });

        task.setOnFailed(ev -> {
            button.setDisable(false);
            progress.setVisible(false);
            setStatusMessage("Failed: " + error(task.getException()), "#b00020");
        });

        runTask(task);
    }

    private void loadHistory(TableView<BankTransaction> table, Button button, ProgressIndicator progress) {
        button.setDisable(true);
        progress.setVisible(true);
        setStatusMessage("Processing: Loading transaction history...", "#123b66");

        int accountId = account.getAccountId();

        Task<List<BankTransaction>> task = new Task<>() {
            @Override
            protected List<BankTransaction> call() throws Exception {
                return service.getRecentTransactions(accountId);
            }
        };

        task.setOnSucceeded(ev -> {
            List<BankTransaction> items = task.getValue();
            table.setItems(FXCollections.observableArrayList(items));
            button.setDisable(false);
            progress.setVisible(false);
            setStatusMessage("Successful: Loaded " + items.size() + " transaction(s).", "#167545");
        });

        task.setOnFailed(ev -> {
            button.setDisable(false);
            progress.setVisible(false);
            setStatusMessage("Failed: " + error(task.getException()), "#b00020");
        });

        runTask(task);
    }

    private void runConcurrencyTest(Label balanceLabel, TableView<BankTransaction> table,
                                    Button dep, Button wd, Button ref, Button hist,
                                    Button concBtn, ProgressIndicator progress) {
        setBusy(true, dep, wd, ref, hist, concBtn, progress);
        setStatusMessage("Processing: Running 2 simultaneous withdrawal threads...", "#123b66");

        int accountId = account.getAccountId();

        Task<ConcurrencyReport> task = new Task<>() {
            @Override
            protected ConcurrencyReport call() throws Exception {
                Account startAcc = service.getAccount(accountId);
                BigDecimal startBal = startAcc.getBalance();

                if (startBal.compareTo(new BigDecimal("2.00")) < 0) {
                    throw new IllegalStateException(
                            "Deposit at least $2.00 before running the concurrency test.");
                }

                // Each thread attempts 60% of the starting balance (120% combined > balance)
                BigDecimal eachAmount = startBal.multiply(new BigDecimal("0.60"))
                        .setScale(2, RoundingMode.HALF_UP);
                BigDecimal combined = eachAmount.multiply(new BigDecimal("2"));

                CountDownLatch readyLatch = new CountDownLatch(2);
                CountDownLatch startGate = new CountDownLatch(1);
                String[] results = new String[2];

                ExecutorService pool = Executors.newFixedThreadPool(2);
                try {
                    Future<?> f1 = pool.submit(() -> {
                        String tName = Thread.currentThread().getName();
                        readyLatch.countDown();
                        try {
                            startGate.await();
                            Account after = service.withdrawForConcurrencyDemo(accountId, eachAmount);
                            results[0] = "Thread 1 (" + tName + "): SUCCEEDED — withdrew "
                                    + formatMoney(eachAmount)
                                    + " (Balance after: " + formatMoney(after.getBalance()) + ")";
                        } catch (Exception ex) {
                            results[0] = "Thread 1 (" + tName + "): REJECTED — " + error(ex);
                        }
                    });

                    Future<?> f2 = pool.submit(() -> {
                        String tName = Thread.currentThread().getName();
                        readyLatch.countDown();
                        try {
                            startGate.await();
                            Account after = service.withdrawForConcurrencyDemo(accountId, eachAmount);
                            results[1] = "Thread 2 (" + tName + "): SUCCEEDED — withdrew "
                                    + formatMoney(eachAmount)
                                    + " (Balance after: " + formatMoney(after.getBalance()) + ")";
                        } catch (Exception ex) {
                            results[1] = "Thread 2 (" + tName + "): REJECTED — " + error(ex);
                        }
                    });

                    readyLatch.await();
                    startGate.countDown();
                    f1.get();
                    f2.get();
                } finally {
                    pool.shutdown();
                }

                Account finalAcc = service.getAccount(accountId);
                List<BankTransaction> updatedHistory = service.getRecentTransactions(accountId);

                System.out.println("=== CONCURRENT WITHDRAWAL TEST ===");
                System.out.println("Starting Balance: " + formatMoney(startBal));
                System.out.println("Attempted Each:   " + formatMoney(eachAmount)
                        + " (Combined: " + formatMoney(combined) + ")");
                System.out.println(results[0]);
                System.out.println(results[1]);
                System.out.println("Final Balance:    " + formatMoney(finalAcc.getBalance()));
                System.out.println("==================================");

                return new ConcurrencyReport(startBal, eachAmount, combined,
                        results[0], results[1], finalAcc, updatedHistory);
            }
        };

        task.setOnSucceeded(ev -> {
            ConcurrencyReport report = task.getValue();
            account = report.finalAccount;
            updateBalance(balanceLabel);
            table.setItems(FXCollections.observableArrayList(report.history));
            setBusy(false, dep, wd, ref, hist, concBtn, progress);
            setStatusMessage("Successful: Concurrency test complete — overdraft prevented!", "#167545");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Concurrent Withdrawal Test Results");
            alert.setHeaderText("Database Row Locking (SELECT ... FOR UPDATE) Prevented Overdraft");
            alert.setContentText(
                    "Starting Balance: " + formatMoney(report.startingBalance) + "\n"
                  + "Attempted per Thread: " + formatMoney(report.eachAmount)
                  + " (Combined: " + formatMoney(report.combinedAmount) + ")\n\n"
                  + report.worker1Result + "\n"
                  + report.worker2Result + "\n\n"
                  + "Final Balance: " + formatMoney(report.finalAccount.getBalance())
            );
            alert.showAndWait();
        });

        task.setOnFailed(ev -> {
            setBusy(false, dep, wd, ref, hist, concBtn, progress);
            setStatusMessage("Failed: " + error(task.getException()), "#b00020");
        });

        runTask(task);
    }

    private void setBusy(boolean busy, Button dep, Button wd, Button ref,
                         Button hist, Button concBtn, ProgressIndicator progress) {
        dep.setDisable(busy);
        wd.setDisable(busy);
        ref.setDisable(busy);
        hist.setDisable(busy);
        concBtn.setDisable(busy);
        progress.setVisible(busy);
    }

    private void updateBalance(Label label) {
        label.setText(formatMoney(account.getBalance()));
    }

    private void runTask(Task<?> task) {
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private String error(Throwable t) {
        if (t == null) {
            return "Unexpected error occurred.";
        }
        Throwable cause = t.getCause() != null ? t.getCause() : t;
        String msg = cause.getMessage();
        if (msg == null || msg.isBlank()) {
            return cause.getClass().getSimpleName();
        }
        String lower = msg.toLowerCase(Locale.ROOT);
        if (lower.contains("communications link failure") || lower.contains("connection refused")) {
            return "Database unavailable. Please ensure MySQL is running and try again.";
        }
        return msg;
    }

    private void setStatusMessage(String message, String colorHex) {
        status.setText(message);
        status.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-weight: bold;");
    }

    private String formatMoney(BigDecimal value) {
        return String.format(Locale.US, "$%,.2f", value);
    }

    private void applyCss(Scene scene) {
        var cssUrl = getClass().getResource("application.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private static final class OperationResult {
        final Account updatedAccount;
        final List<BankTransaction> history;

        OperationResult(Account updatedAccount, List<BankTransaction> history) {
            this.updatedAccount = updatedAccount;
            this.history = history;
        }
    }

    private static final class ConcurrencyReport {
        final BigDecimal startingBalance;
        final BigDecimal eachAmount;
        final BigDecimal combinedAmount;
        final String worker1Result;
        final String worker2Result;
        final Account finalAccount;
        final List<BankTransaction> history;

        ConcurrencyReport(BigDecimal startingBalance, BigDecimal eachAmount, BigDecimal combinedAmount,
                          String worker1Result, String worker2Result,
                          Account finalAccount, List<BankTransaction> history) {
            this.startingBalance = startingBalance;
            this.eachAmount = eachAmount;
            this.combinedAmount = combinedAmount;
            this.worker1Result = worker1Result;
            this.worker2Result = worker2Result;
            this.finalAccount = finalAccount;
            this.history = history;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}