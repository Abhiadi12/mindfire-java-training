package com.mindfire.banking.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Checks the database once at startup so a wrong URL or password stops the app right away.
 *
 * <p>
 * HikariCP opens connections lazily, on the first query. Without this check, the app would
 * start "fine" with bad database settings and only fail on the first customer request.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseStartupCheck implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Runs {@code SELECT 1}. If it throws, Spring Boot stops the application.
     *
     * @param args the startup arguments, not used here
     */
    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        log.info("Database connection check passed");
    }
}
