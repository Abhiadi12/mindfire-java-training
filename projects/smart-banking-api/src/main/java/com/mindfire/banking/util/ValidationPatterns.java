package com.mindfire.banking.util;

/**
 * Regex rules shared by request DTOs, used with {@code @Pattern}.
 *
 * <p>
 * They are plain {@code String} constants because annotation values must be known at
 * compile time. The same rules were used in the console version of this project.
 */
public final class ValidationPatterns {

    /** Starts with a letter, then letters, spaces, dots or apostrophes. 2 to 50 characters. */
    public static final String NAME_REGEX = "^[A-Za-z][A-Za-z .']{1,49}$";

    /** A simple email check: text, {@code @}, domain, dot, and at least 2 letters. */
    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /** An Indian mobile number: 10 digits, starting with 6, 7, 8 or 9. */
    public static final String PHONE_REGEX = "^[6-9]\\d{9}$";

    /** A 3-letter bank code followed by 10 digits, for example {@code MFB0000000001}. */
    public static final String ACCOUNT_NUMBER_REGEX = "^[A-Z]{3}\\d{10}$";

    /** The error message for {@link #ACCOUNT_NUMBER_REGEX}, shared by every place that uses it. */
    public static final String ACCOUNT_NUMBER_MESSAGE = "Account number must be 3 capital letters followed by 10 digits";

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
