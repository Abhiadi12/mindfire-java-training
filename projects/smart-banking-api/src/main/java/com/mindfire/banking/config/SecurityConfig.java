package com.mindfire.banking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    /**
     * Hashes and checks passwords with BCrypt.
     *
     * <p>
     * BCrypt adds a random salt to every hash and is slow on purpose, so stolen hashes are
     * very hard to crack. The default cost of 10 means 2^10 rounds.
     *
     * @return the password encoder used for every login
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
