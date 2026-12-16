package com.mindfire.banking.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;

/**
 * {@link RevokedTokenRepository} built on {@link JdbcTemplate} and plain SQL.
 */
@Repository
@RequiredArgsConstructor
public class JdbcRevokedTokenRepository implements RevokedTokenRepository {

    private static final String INSERT_IGNORE =
            "INSERT IGNORE INTO revoked_token (jti, expires_at) VALUES (?, ?)";
    private static final String EXISTS_BY_JTI =
            "SELECT EXISTS (SELECT 1 FROM revoked_token WHERE jti = ?)";
    private static final String DELETE_EXPIRED =
            "DELETE FROM revoked_token WHERE expires_at < ?";

    private final JdbcTemplate jdbcTemplate;

    /**
     * Inserts the token id. {@code INSERT IGNORE} skips it if it is already there.
     *
     * @param jti       the token id
     * @param expiresAt when the token would have expired
     */
    @Override
    public void save(String jti, Instant expiresAt) {
        jdbcTemplate.update(INSERT_IGNORE, jti, Timestamp.from(expiresAt));
    }

    /**
     * Checks whether a token was logged out.
     *
     * @param jti the token id
     * @return {@code true} if the token was logged out
     */
    @Override
    public boolean existsByJti(String jti) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EXISTS_BY_JTI, Boolean.class, jti));
    }

    /**
     * Deletes rows for tokens that have expired by now.
     *
     * @param now the current time
     * @return how many rows were deleted
     */
    @Override
    public int deleteExpiredBefore(Instant now) {
        return jdbcTemplate.update(DELETE_EXPIRED, Timestamp.from(now));
    }
}
