package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.employee.entity.RefreshToken;
import com.mindfire.leave.employee.exception.InvalidRefreshTokenException;
import com.mindfire.leave.employee.repository.RefreshTokenRepository;
import com.mindfire.leave.employee.service.RefreshTokenService;
import com.mindfire.leave.employee.util.RefreshTokenGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/** Default {@link RefreshTokenService}. Stores only hashes. */
@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration validFor;

    /**
     * Written by hand, because {@code @Value} has to be on the parameter.
     *
     * @param refreshTokenRepository saves the tokens
     * @param validFor               how long a login lasts, from the settings
     */
    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   @Value("${app.refresh-token.valid-for}") Duration validFor) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.validFor = validFor;
    }

    /**
     * Creates a token that ends a fixed time from now.
     *
     * @param userId   the employee id or admin id
     * @param tenantId the company, or {@code null} for an admin
     * @return the token for the client
     */
    @Override
    public String create(Long userId, Long tenantId) {
        return save(userId, tenantId, Instant.now().plus(validFor));
    }

    /**
     * Finds the token, refuses it if it is too old, then cancels it, so it can't be used again.
     *
     * @param token the token from the client
     * @return its row
     */
    @Override
    @Transactional
    public RefreshToken use(String token) {
        String hash = RefreshTokenGenerator.hash(token);
        RefreshToken saved = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(InvalidRefreshTokenException::new);
        if (saved.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException();
        }
        if (refreshTokenRepository.revoke(hash) == 0) {
            throw new InvalidRefreshTokenException();
        }
        return saved;
    }

    /**
     * Keeps the old end time, so a login never lasts longer than the setting.
     *
     * @param old the token that was just used
     * @return the token for the client
     */
    @Override
    public String createNext(RefreshToken old) {
        return save(old.getUserId(), old.getTenantId(), old.getExpiresAt());
    }

    /**
     * Cancels a token.
     *
     * @param token the token from the client
     */
    @Override
    @Transactional
    public void cancel(String token) {
        refreshTokenRepository.revoke(RefreshTokenGenerator.hash(token));
    }

    /**
     * Makes a random token and saves its hash.
     *
     * @param userId    the employee id or admin id
     * @param tenantId  the company, or {@code null} for an admin
     * @param expiresAt when it ends
     * @return the token itself, which is not stored anywhere
     */
    private String save(Long userId, Long tenantId, Instant expiresAt) {
        String token = RefreshTokenGenerator.generate();
        refreshTokenRepository.save(RefreshToken.builder()
                .tokenHash(RefreshTokenGenerator.hash(token))
                .userId(userId)
                .tenantId(tenantId)
                .expiresAt(expiresAt)
                .build());
        return token;
    }
}
