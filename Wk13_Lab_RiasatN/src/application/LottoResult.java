package application;

import java.time.LocalDateTime;
import java.util.List;

public class LottoResult {

    private final int runId;
    private final int minimumNumber;
    private final int maximumNumber;
    private final int quantity;
    private final List<Integer> numbers;
    private final LocalDateTime createdAt;

    public LottoResult(int runId, int minimumNumber, int maximumNumber,
                       int quantity, List<Integer> numbers, LocalDateTime createdAt) {
        this.runId = runId;
        this.minimumNumber = minimumNumber;
        this.maximumNumber = maximumNumber;
        this.quantity = quantity;
        this.numbers = List.copyOf(numbers);
        this.createdAt = createdAt;
    }

    public int getRunId() { return runId; }
    public int getMinimumNumber() { return minimumNumber; }
    public int getMaximumNumber() { return maximumNumber; }
    public int getQuantity() { return quantity; }
    public List<Integer> getNumbers() { return numbers; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public String getFormattedNumbers() {
        return numbers.toString().replace("[", "").replace("]", "");
    }
}