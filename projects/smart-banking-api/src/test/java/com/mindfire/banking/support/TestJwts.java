package com.mindfire.banking.support;

import com.mindfire.banking.security.JwtConfig;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

import java.time.Instant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * Builds logged-in users for tests without signing real tokens.
 */
public final class TestJwts {

    private TestJwts() {
    }

    /**
     * A decoded admin token.
     *
     * @return the token
     */
    public static Jwt adminJwt() {
        return base("admin@mindfire.bank").claim(JwtConfig.ROLE_CLAIM, "ADMIN").build();
    }

    /**
     * A decoded customer token.
     *
     * @param customerId the customer id in the token
     * @return the token
     */
    public static Jwt customerJwt(long customerId) {
        return base("asha@example.com")
                .claim(JwtConfig.ROLE_CLAIM, "CUSTOMER")
                .claim(JwtConfig.CUSTOMER_ID_CLAIM, customerId)
                .build();
    }

    /**
     * Makes a MockMvc request run as the admin.
     *
     * @return the request post-processor
     */
    public static JwtRequestPostProcessor asAdmin() {
        return jwt().jwt(adminJwt()).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    /**
     * Makes a MockMvc request run as a customer.
     *
     * @param customerId the customer id in the token
     * @return the request post-processor
     */
    public static JwtRequestPostProcessor asCustomer(long customerId) {
        return jwt().jwt(customerJwt(customerId)).authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
    }

    /**
     * The parts every test token shares.
     *
     * @param subject the username
     * @return a builder to add the role claims to
     */
    private static Jwt.Builder base(String subject) {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        return Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .issuer(JwtConfig.ISSUER)
                .subject(subject)
                .jti("test-jti")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800));
    }
}
