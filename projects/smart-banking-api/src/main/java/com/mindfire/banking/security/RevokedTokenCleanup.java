package com.mindfire.banking.security;

import com.mindfire.banking.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Deletes logged-out tokens once they have expired.
 *
 * <p>
 * An expired token is refused anyway, so its row in {@code revoked_token} is no longer needed.
 * Without this job the table would grow forever.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RevokedTokenCleanup {

    private final RevokedTokenRepository revokedTokenRepository;

    /**
     * Runs at the start of every hour by default. The schedule can be changed with
     * {@code banking.token.cleanup-cron}, for example to test it.
     */
    @Scheduled(cron = "${banking.token.cleanup-cron:0 0 * * * *}")
    public void deleteExpiredTokens() {
        int deleted = revokedTokenRepository.deleteExpiredBefore(Instant.now());
        log.info("Deleted {} expired logged-out token(s)", deleted);
    }
}
