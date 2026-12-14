package com.claudelessons.security.attacks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lesson 01 of Spring Security: the attacks Spring Security protects you from.
 *
 * Each package is one attack, with a VULNERABLE endpoint and a SAFE endpoint side by side:
 *   csrf/  -> Cross-Site Request Forgery
 *   xss/   -> Cross-Site Scripting
 *   cors/  -> Cross-Origin Resource Sharing (a browser rule, not an attack)
 *   sqli/  -> SQL Injection
 *
 * Run:   ./mvnw spring-boot:run      then log in at http://localhost:8080 as user / password
 * Steps: see NOTES.md, section "Try it yourself".
 */
@SpringBootApplication
public class CommonAttacksApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommonAttacksApplication.class, args);
    }
}
