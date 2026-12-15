package com.mindfire.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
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
