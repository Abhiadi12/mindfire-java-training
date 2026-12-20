package com.mindfire.employee_leave_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the Employee Leave &amp; Approval REST API.
 *
 * <p>
 * {@code @ConfigurationPropertiesScan} finds {@code @ConfigurationProperties} records such as
 * {@code AppProperties}, so they need no extra {@code @EnableConfigurationProperties}.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class EmployeeLeaveApiApplication {

    /**
     * Starts the embedded web server and the Spring application context.
     *
     * @param args command-line arguments, for example {@code --spring.profiles.active=prod}
     */
    public static void main(String[] args) {
        SpringApplication.run(EmployeeLeaveApiApplication.class, args);
    }
}
