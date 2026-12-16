package com.mindfire.banking.service;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.dto.request.LoginRequest;
import com.mindfire.banking.dto.response.LoginResponse;
import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.exception.InvalidCredentialsException;
import com.mindfire.banking.repository.AppUserRepository;
import com.mindfire.banking.repository.RevokedTokenRepository;
import com.mindfire.banking.security.JwtConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

/**
 * Default {@link AuthService}.
 *
 * <p>
 * Logs user ids only, never usernames, passwords or tokens.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AppUserRepository appUserRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final BankingProperties bankingProperties;

    /**
     * Finds the login by username, checks the password against the BCrypt hash, and signs a
     * token with the user's id, role and, for customers, customer id.
     *
     * @param request the username and password
     * @return the token and its details
     * @throws InvalidCredentialsException if the username or password is wrong
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        String username = request.username().toLowerCase(Locale.ROOT);
        AppUser user = appUserRepository.findByUsername(username)
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        Instant now = Instant.now();
        Duration lifetime = Duration.ofMinutes(bankingProperties.token().expiryMinutes());
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.ISSUER)
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .claim(JwtConfig.ROLE_CLAIM, user.getRole().name());
        if (user.getCustomerId() != null) {
            claims.claim(JwtConfig.CUSTOMER_ID_CLAIM, user.getCustomerId());
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        log.info("User {} logged in", user.getId());
        return new LoginResponse(token, TOKEN_TYPE, lifetime.toSeconds(), user.getRole());
    }

    /**
     * Saves the token's id and expiry in {@code revoked_token}.
     *
     * @param jwt the caller's current token
     */
    @Override
    public void logout(Jwt jwt) {
        revokedTokenRepository.save(jwt.getId(), jwt.getExpiresAt());
        log.info("Token {} logged out", jwt.getId());
    }
}
