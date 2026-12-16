package com.mindfire.banking.security;

import com.mindfire.banking.config.BankingProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * The beans that create and check login tokens (JWTs).
 *
 * <p>
 * One secret key signs tokens at login ({@link JwtEncoder}) and checks them on every request
 * ({@link JwtDecoder}). That is the HS256 algorithm: the same key does both jobs.
 */
@Configuration
public class JwtConfig {

    /** Put in the {@code iss} claim of every token and checked on every request. */
    public static final String ISSUER = "smart-banking-api";

    /** Name of the claim that holds the user's role. */
    public static final String ROLE_CLAIM = "role";

    /** Name of the claim that holds the customer id, present only for customers. */
    public static final String CUSTOMER_ID_CLAIM = "customerId";

    /**
     * The HS256 signing key, built from {@code banking.token.secret}.
     *
     * @param bankingProperties the application settings
     * @return the secret key
     */
    @Bean
    public SecretKey jwtSecretKey(BankingProperties bankingProperties) {
        byte[] keyBytes = bankingProperties.token().secret().getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    /**
     * Creates signed tokens at login.
     *
     * @param jwtSecretKey the signing key
     * @return the encoder
     */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    /**
     * Checks the token on every request: algorithm HS256, signature, expiry, issuer,
     * and that the token was not logged out.
     *
     * @param jwtSecretKey          the signing key
     * @param revokedTokenValidator the logout check
     * @return the decoder used by Spring's bearer token filter
     */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey, RevokedTokenValidator revokedTokenValidator) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(ISSUER),
                revokedTokenValidator));
        return decoder;
    }

    /**
     * Turns the {@code role} claim into a Spring authority, for example {@code ADMIN} into
     * {@code ROLE_ADMIN}, so rules like {@code hasRole("ADMIN")} work.
     *
     * @return the converter used after a token is checked
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
}
