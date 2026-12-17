package com.mindfire.banking.support;

import com.mindfire.banking.config.SecurityConfig;
import com.mindfire.banking.security.JwtConfig;
import com.mindfire.banking.security.SecurityErrorHandler;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/**
 * Adds the real security rules to a {@code @WebMvcTest}, so controller tests also check
 * 401 and 403. Tests log in with {@link TestJwts} instead of real tokens.
 */
@TestConfiguration
@Import({SecurityConfig.class, SecurityErrorHandler.class})
public class WebTestConfig {

    /**
     * The real role converter from {@link JwtConfig}.
     *
     * @return the converter
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        return new JwtConfig().jwtAuthenticationConverter();
    }

    /**
     * A decoder that rejects every real token, so a hand-written bearer token gets a 401.
     *
     * @return the decoder
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        return token -> {
            throw new BadJwtException("Tests log in with TestJwts, not real tokens");
        };
    }
}
