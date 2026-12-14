package com.mindfire.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * TEMPORARY security setup: every request is allowed.
 *
 * <p>
 * With spring-boot-starter-security on the classpath and no configuration, Spring locks every
 * endpoint behind a login with a generated password. This class switches that off so the
 * customer and account APIs can be built and tested first.
 */
@Configuration
public class SecurityConfig {

    /**
     * Allows all requests and turns off CSRF, which only protects browser sessions with cookies.
     * A REST API used with tokens does not need it.
     *
     * @param http Spring Security's builder for the filter chain
     * @return the filter chain every request passes through
     * @throws Exception if the configuration cannot be built
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }
}
