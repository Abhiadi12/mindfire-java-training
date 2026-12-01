package com.mindfire.banking.validation;

import java.util.regex.Pattern;

/**
 * All regular expressions used for input checks, kept in one place.
 *
 * <p>
 * Each pattern is compiled once when the class loads and reused,
 * which is faster than {@code String.matches()}, which compiles the regex on every call.
 */
public final class ValidationPatterns {

    /** Letters, spaces, dots and apostrophes, 2 to 50 characters. Example: "Rahul D'Souza". */
    public static final Pattern NAME_REGEX = Pattern.compile("^[A-Za-z][A-Za-z .']{1,49}$");

    /** Simple email shape: name@domain.tld. Example: "rahul.sharma@mail.com". */
    public static final Pattern EMAIL_REGEX = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Indian mobile number: 10 digits starting with 6, 7, 8 or 9. Example: "9876543210". */
    public static final Pattern PHONE_REGEX = Pattern.compile("^[6-9]\\d{9}$");

    private ValidationPatterns() {
    }
}
