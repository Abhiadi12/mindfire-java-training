package com.mindfire.banking.util;

import com.mindfire.banking.exception.BadInputException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Rules every money value in the app follows.
 *
 * <p>
 * Money is always a {@link BigDecimal} with exactly 2 decimal places (rupees and paise).
 * Amounts with more than 2 decimals, such as 10.005, are rejected instead of being
 * silently rounded, because rounding someone's money without telling them is a bug.
 *
 * <p>
 * Compare money with {@code compareTo}, never {@code equals}: {@code new BigDecimal("5.0")}
 * and {@code new BigDecimal("5.00")} are not {@code equals} because their scales differ.
 */
public final class MoneyUtils {

    /** Number of decimal places used for every amount and balance. */
    public static final int SCALE = 2;

    private MoneyUtils() {
    }

    /**
     * Brings a value to 2 decimal places without changing it, so 500 becomes 500.00.
     *
     * @param value the amount
     * @param field name used in error messages, for example "amount"
     * @return the same value with scale 2
     * @throws BadInputException if the value is null or has more than 2 decimal places
     */
    public static BigDecimal normalize(BigDecimal value, String field) {
        if (value == null) {
            throw new BadInputException(capitalize(field) + " is required");
        }
        try {
            return value.setScale(SCALE, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new BadInputException(capitalize(field) + " can have at most " + SCALE
                    + " decimal places: " + value.toPlainString());
        }
    }

    /**
     * Normalizes an amount that must be greater than zero, such as a deposit.
     *
     * @param value the amount
     * @param field name used in error messages
     * @return the amount with scale 2
     * @throws BadInputException if the value is null, zero, negative or has more than 2 decimals
     */
    public static BigDecimal requirePositive(BigDecimal value, String field) {
        BigDecimal normalized = normalize(value, field);
        if (normalized.signum() <= 0) {
            throw new BadInputException(capitalize(field) + " must be greater than zero: " + normalized);
        }
        return normalized;
    }

    /**
     * Normalizes an amount that may be zero but never negative, such as an opening balance.
     *
     * @param value the amount
     * @param field name used in error messages
     * @return the amount with scale 2
     * @throws BadInputException if the value is null, negative or has more than 2 decimals
     */
    public static BigDecimal requireNonNegative(BigDecimal value, String field) {
        BigDecimal normalized = normalize(value, field);
        if (normalized.signum() < 0) {
            throw new BadInputException(capitalize(field) + " must not be negative: " + normalized);
        }
        return normalized;
    }

    /**
     * Makes the first letter upper case, so "amount" becomes "Amount" at the start of a message.
     */
    private static String capitalize(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
