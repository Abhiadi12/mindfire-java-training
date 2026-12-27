package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/** Reads and saves refresh tokens. */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Finds a token by its hash.
     *
     * @param tokenHash the hash
     * @return the token, or empty
     */
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /**
     * Cancels a token. If two requests come at the same moment, only one of them gets a 1.
     *
     * @param tokenHash the hash
     * @return 1 if it was cancelled now, 0 if it is unknown or was cancelled before
     */
    @Modifying
    @Query("UPDATE RefreshToken t SET t.revoked = true WHERE t.tokenHash = :tokenHash AND t.revoked = false")
    int revoke(String tokenHash);
}
