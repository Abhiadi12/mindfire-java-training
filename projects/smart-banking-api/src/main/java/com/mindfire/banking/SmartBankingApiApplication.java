package com.mindfire.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point of the Smart Banking REST API.
 *
 * <p>
 * {@code @EnableScheduling} turns on {@code @Scheduled} jobs, such as the hourly clean-up of
 * logged-out tokens.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class SmartBankingApiApplication {

    /**
     * Starts the embedded web server and the Spring application context.
     *
     * @param args command-line arguments, for example {@code --spring.profiles.active=prod}
     */
    public static void main(String[] args) {
        SpringApplication.run(SmartBankingApiApplication.class, args);
    }
}
