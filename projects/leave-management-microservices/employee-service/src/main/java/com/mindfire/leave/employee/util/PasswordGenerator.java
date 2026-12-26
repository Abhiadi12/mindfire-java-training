package com.mindfire.leave.employee.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;

/** Makes random first passwords. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PasswordGenerator {

    private static final String LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final int LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Makes a password of 12 characters, where every fourth one is a digit.
     *
     * @return the password, for example {@code kTb7PmQ4xWa9}
     */
    public static String generate() {
        StringBuilder password = new StringBuilder();
        for (int i = 1; i <= LENGTH; i++) {
            String source = i % 4 == 0 ? DIGITS : LETTERS;
            password.append(source.charAt(RANDOM.nextInt(source.length())));
        }
        return password.toString();
    }
}
