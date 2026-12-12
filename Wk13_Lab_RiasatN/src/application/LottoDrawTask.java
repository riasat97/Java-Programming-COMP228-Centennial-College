package application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import javafx.application.Platform;

// ==================== [2A. RUNNABLE BACKGROUND WORKER] ====================
public class LottoDrawTask implements Runnable {
// ==========================================================================

    private final int minimum;
    private final int maximum;
    private final int quantity;
    private final SecureLottoGenerator generator;
    private final LottoResultDao dao;
    private final Consumer<LottoResult> onSuccess;
    private final Consumer<String> onFailure;
    private final Runnable onFinished;

    public LottoDrawTask(int minimum, int maximum, int quantity,
                         SecureLottoGenerator generator, LottoResultDao dao,
                         Consumer<LottoResult> onSuccess,
                         Consumer<String> onFailure,
                         Runnable onFinished) {
        this.minimum = minimum;
        this.maximum = maximum;
        this.quantity = quantity;
        this.generator = generator;
        this.dao = dao;
        this.onSuccess = onSuccess;
        this.onFailure = onFailure;
        this.onFinished = onFinished;
    }

    // ==================== [2B. RUN() + PLATFORM.RUNLATER()] ====================
    @Override
    public void run() {
        try {
            List<Integer> numbers = generator.generate(minimum, maximum, quantity);
            String formatted = numbers.stream()
                    .map(String::valueOf)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");

            // A run is treated as completed only after the database insert succeeds.
            int databaseId = dao.save(minimum, maximum, quantity, formatted);
            LottoResult result = new LottoResult(
                    databaseId, minimum, maximum, quantity, numbers, LocalDateTime.now());

            Platform.runLater(() -> onSuccess.accept(result));
        } catch (Exception exception) {
            String message = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
            Platform.runLater(() -> onFailure.accept(message));
        } finally {
            Platform.runLater(onFinished);
        }
    }
    // ===========================================================================
}