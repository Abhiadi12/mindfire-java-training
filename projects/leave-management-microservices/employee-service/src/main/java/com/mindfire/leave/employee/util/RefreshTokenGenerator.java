package com.mindfire.leave.employee.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/** Makes random refresh tokens and their hashes. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RefreshTokenGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Makes a token from 32 random bytes, which nobody can guess.
     *
     * @return the token
     */
    public static String generate() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Hashes a token with SHA-256. The same token always gives the same hash, so we can search for
     * it. BCrypt can't do that, because it adds a random salt.
     *
     * @param token the token
     * @return 64 letters and digits
     */
    public static String hash(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Every Java version has SHA-256", ex);
        }
    }
}
