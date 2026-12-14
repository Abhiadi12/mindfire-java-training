package com.claudelessons.security.attacks.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

/**
 * Same config as the video, plus comments and the CORS block merged in.
 *
 * Reading the chain top to bottom:
 *  1. sessionManagement IF_REQUIRED -> after login the server creates an HttpSession and
 *     the browser gets a JSESSIONID cookie. This is "stateful" auth, and stateful auth is
 *     exactly what makes CSRF possible (the browser attaches that cookie automatically).
 *  2. csrf -> ON by default. Shown explicitly here so you remember it exists.
 *     It only checks "unsafe" methods: POST, PUT, PATCH, DELETE. GET/HEAD/OPTIONS/TRACE are NOT checked.
 *  3. cors -> which OTHER origins' JavaScript may read our responses.
 *  4. authorizeHttpRequests -> everything needs login, except /steal (the attacker's fake server).
 *  5. formLogin -> Spring's default /login page.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** The "frontend" we trust. Our attacker-site/ pages are served from here in the demo. */
    public static final String TRUSTED_FRONTEND = "http://localhost:9090";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

            // Default = enabled. NEVER write csrf(c -> c.disable()) for a cookie/session based app.
            .csrf(Customizer.withDefaults())

            .cors(cors -> cors.configurationSource(request -> {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(List.of(TRUSTED_FRONTEND));          // exact origin, never "*" with credentials
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
                config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                config.setAllowCredentials(true);                              // allow cookies on cross-origin calls
                return config;
            }))

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/steal").permitAll()   // attacker's collector; must be reachable without login
                    .anyRequest().authenticated())

            .formLogin(Customizer.withDefaults());

        return http.build();
    }
}
