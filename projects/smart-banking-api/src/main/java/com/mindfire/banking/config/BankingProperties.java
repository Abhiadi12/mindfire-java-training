package com.mindfire.banking.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import static com.mindfire.banking.util.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.PASSWORD_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.PASSWORD_REGEX;

/**
 * Settings under {@code banking.*} in {@code application.yml}, loaded into a typed object.
 *
 * <p>
 * Validated at startup, so a missing or wrong value stops the app right away.
 *
 * @param bankCode the code of the bank that owns new accounts, for example {@code MFB}
 * @param admin    the first admin login, created at startup if it does not exist
 */
@Validated
@ConfigurationProperties(prefix = "banking")
public record BankingProperties(
        @NotBlank(message = "banking.bank-code is required")
        @Pattern(regexp = "^[A-Z]{3}$", message = "banking.bank-code must be 3 capital letters")
        String bankCode,

        @Valid
        @NotNull(message = "banking.admin is required")
        Admin admin) {

    /**
     * The first admin login. In prod both values come from environment variables.
     *
     * @param username the admin's email, used to log in
     * @param password the admin's starting password, stored only as a BCrypt hash
     */
    public record Admin(
            @NotBlank(message = "banking.admin.username is required")
            @Pattern(regexp = EMAIL_REGEX, message = "banking.admin.username must be an email")
            String username,

            @NotBlank(message = "banking.admin.password is required")
            @Pattern(regexp = PASSWORD_REGEX, message = "banking.admin.password: " + PASSWORD_MESSAGE)
            String password) {
    }
}
