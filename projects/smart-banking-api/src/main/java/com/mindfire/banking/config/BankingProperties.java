package com.mindfire.banking.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
 * @param token    how login tokens are signed and how long they last
 */
@Validated
@ConfigurationProperties(prefix = "banking")
public record BankingProperties(
        @NotBlank(message = "banking.bank-code is required")
        @Pattern(regexp = "^[A-Z]{3}$", message = "banking.bank-code must be 3 capital letters")
        String bankCode,

        @Valid
        @NotNull(message = "banking.admin is required")
        Admin admin,

        @Valid
        @NotNull(message = "banking.token is required")
        Token token) {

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

    /**
     * Login token settings. In prod the secret comes from the {@code JWT_SECRET} environment variable.
     *
     * @param secret        the HS256 signing key; at least 32 characters, because HS256 needs 256 bits
     * @param expiryMinutes how long a token stays valid after login
     */
    public record Token(
            @NotBlank(message = "banking.token.secret is required")
            @Size(min = 32, message = "banking.token.secret must be at least 32 characters")
            String secret,

            @Min(value = 1, message = "banking.token.expiry-minutes must be at least 1")
            @Max(value = 1440, message = "banking.token.expiry-minutes must be at most 1440")
            int expiryMinutes) {
    }
}
