package com.mindfire.leave.leaves;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Starts the leave service. It also scans {@code common-lib}, so the token check, the exception
 * handler and the request id filter are active here.
 */
@EnableFeignClients
@SpringBootApplication(scanBasePackages = "com.mindfire.leave")
public class LeaveServiceApplication {

    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(LeaveServiceApplication.class, args);
    }
}
