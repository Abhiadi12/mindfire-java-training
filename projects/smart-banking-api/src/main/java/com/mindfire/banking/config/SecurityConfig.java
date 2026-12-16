package com.mindfire.banking.config;

import com.mindfire.banking.security.SecurityErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Who may call which endpoint.
 *
 * <p>
 * Every request except login and Swagger needs a JWT in the {@code Authorization: Bearer}
 * header. Spring's own bearer token filter reads and checks it; this class only sets the rules.
 *
 * <p>
 * Role rules live here. "Only your own account" rules need the data, so they are checked in
 * the controllers with {@link com.mindfire.banking.security.AccessChecker}.
 */
@Configuration
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String CUSTOMER = "CUSTOMER";

    /**
     * Builds the security filter chain.
     *
     * <ul>
     *   <li>No CSRF and no session: each request brings its own token, nothing is remembered.</li>
     *   <li>Admin only: create and list customers, open accounts.</li>
     *   <li>Customer only: withdraw and transfer, so staff can never take a customer's money.</li>
     *   <li>Everything else: any logged-in user.</li>
     * </ul>
     *
     * @param http                       Spring Security's builder for the filter chain
     * @param jwtAuthenticationConverter turns the token's role claim into {@code ROLE_...}
     * @param securityErrorHandler       writes 401 and 403 in our JSON format
     * @return the filter chain every request passes through
     * @throws Exception if the configuration cannot be built
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter,
                                                   SecurityErrorHandler securityErrorHandler) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/customers", "/api/v1/accounts").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/v1/customers").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/v1/accounts/*/withdraw", "/api/v1/transfers")
                        .hasRole(CUSTOMER)
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler))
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
