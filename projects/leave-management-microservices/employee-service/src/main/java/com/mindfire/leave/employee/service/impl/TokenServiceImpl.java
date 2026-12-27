package com.mindfire.leave.employee.service.impl;

import com.mindfire.leave.employee.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Default {@link TokenService}. */
@Service
public class TokenServiceImpl implements TokenService {

    private final JwtEncoder jwtEncoder;
    private final Duration validFor;

    /**
     * Written by hand, because {@code @Value} has to be on the parameter.
     *
     * @param jwtEncoder signs the token
     * @param validFor   how long a token works, from the settings
     */
    public TokenServiceImpl(JwtEncoder jwtEncoder, @Value("${app.jwt.valid-for}") Duration validFor) {
        this.jwtEncoder = jwtEncoder;
        this.validFor = validFor;
    }

    /**
     * Puts the id, role and company in a token and signs it. Anyone can read a token, so it holds
     * no email or name.
     *
     * @param userId   the employee id or admin id
     * @param role     EMPLOYEE, MANAGER or ADMIN
     * @param tenantId the company, or {@code null} for an admin
     * @return the token
     */
    @Override
    public String createToken(Long userId, String role, Long tenantId) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(validFor))
                .claim("role", role);
        if (tenantId != null) {
            claims.claim("tenantId", tenantId);
        }
        return jwtEncoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
    }
}
