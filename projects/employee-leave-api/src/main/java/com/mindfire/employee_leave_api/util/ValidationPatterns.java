package com.mindfire.employee_leave_api.util;

/**
 * Regex rules shared by request DTOs and settings, used with {@code @Pattern}.
 *
 * <p>
 * They are plain {@code String} constants because annotation values must be known at
 * compile time.
 */
public final class ValidationPatterns {

    /** A simple email check: text, {@code @}, domain, dot, and at least 2 letters. */
    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /**
     * 8 to 64 visible ASCII characters with at least one letter and one digit, no spaces.
     * ASCII keeps every password under BCrypt's 72-byte limit.
     */
    public static final String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d)[\\x21-\\x7E]{8,64}$";

    /** The error message for {@link #PASSWORD_REGEX}, shared by every place that uses it. */
    public static final String PASSWORD_MESSAGE =
            "Password must be 8-64 characters with at least one letter and one digit, and no spaces";

    private ValidationPatterns() {
    }
}
