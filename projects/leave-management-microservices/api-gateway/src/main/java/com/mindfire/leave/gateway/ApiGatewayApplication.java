package com.mindfire.leave.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the API gateway, the only address that clients call. The routes are in
 * {@code config-repo/api-gateway.yml}.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
