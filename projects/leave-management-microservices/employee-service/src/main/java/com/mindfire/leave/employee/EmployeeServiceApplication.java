package com.mindfire.leave.employee;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the employee service. It also scans {@code common-lib}, so the shared exception handler
 * and request id filter are active here.
 */
@SpringBootApplication(scanBasePackages = "com.mindfire.leave")
public class EmployeeServiceApplication {

    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
