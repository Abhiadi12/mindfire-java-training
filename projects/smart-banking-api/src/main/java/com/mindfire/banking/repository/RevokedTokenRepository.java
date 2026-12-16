package com.mindfire.banking.repository;

import java.time.Instant;

/**
 * Stores the ids of logged-out tokens.
 */
public interface RevokedTokenRepository {

    /**
     * Marks a token as logged out. Doing it twice for the same token is harmless.
     *
     * @param jti       the token id
     * @param expiresAt when the token would have expired
     */
    void save(String jti, Instant expiresAt);

    /**
     * Checks whether a token was logged out.
     *
     * @param jti the token id
     * @return {@code true} if the token was logged out
     */
    boolean existsByJti(String jti);

    /**
     * Deletes rows for tokens that have expired by now.
     *
     * @param now the current time
     * @return how many rows were deleted
     */
    int deleteExpiredBefore(Instant now);
}
