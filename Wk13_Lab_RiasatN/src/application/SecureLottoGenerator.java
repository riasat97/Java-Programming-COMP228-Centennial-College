package application;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SecureLottoGenerator {

    public static final int MIN_ALLOWED = 0;
    public static final int MAX_ALLOWED = 100;

    // ==================== [1. SECURERANDOM IMPLEMENTATION] ====================
    private final SecureRandom secureRandom = new SecureRandom();
    // ==========================================================================

    public void validate(int minimum, int maximum, int quantity) {
        if (minimum < MIN_ALLOWED || minimum > MAX_ALLOWED) {
            throw new IllegalArgumentException(
                    "Minimum number must be between " + MIN_ALLOWED + " and " + MAX_ALLOWED + ".");
        }
        if (maximum < MIN_ALLOWED || maximum > MAX_ALLOWED) {
            throw new IllegalArgumentException(
                    "Maximum number must be between " + MIN_ALLOWED + " and " + MAX_ALLOWED + ".");
        }
        if (minimum > maximum) {
            throw new IllegalArgumentException(
                    "Minimum number must be less than or equal to maximum number.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity of balls must be a positive whole number.");
        }
        int available = maximum - minimum + 1;
        if (quantity > available) {
            throw new IllegalArgumentException(
                    "Quantity (" + quantity + ") exceeds available unique values ("
                  + available + ") in range " + minimum + " to " + maximum + ".");
        }
    }

    // ==================== [1B. UNIQUE NUMBERS & ASCENDING SORT] ====================
    public List<Integer> generate(int minimum, int maximum, int quantity) {
        validate(minimum, maximum, quantity);

        List<Integer> availableNumbers = new ArrayList<>();
        for (int i = minimum; i <= maximum; i++) {
            availableNumbers.add(i);
        }

        Collections.shuffle(availableNumbers, secureRandom);

        List<Integer> selectedNumbers = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            selectedNumbers.add(availableNumbers.get(i));
        }

        Collections.sort(selectedNumbers);
        return selectedNumbers;
    }
    // ===============================================================================
}