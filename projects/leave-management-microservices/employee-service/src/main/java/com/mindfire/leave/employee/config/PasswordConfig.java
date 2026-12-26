package com.mindfire.leave.employee.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** The tool that hashes and checks passwords. */
@Configuration
public class PasswordConfig {

    /**
     * BCrypt is slow on purpose and adds a random salt, so stolen hashes are hard to crack.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
