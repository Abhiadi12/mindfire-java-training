package com.mindfire.employee_leave_api.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import static com.mindfire.employee_leave_api.util.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.employee_leave_api.util.ValidationPatterns.PASSWORD_MESSAGE;
import static com.mindfire.employee_leave_api.util.ValidationPatterns.PASSWORD_REGEX;

/**
 * Settings under {@code app.*} in {@code application.yml}, loaded into a typed object.
 *
 * <p>
 * Validated at startup, so a missing or wrong value stops the app right away.
 *
 * @param admin the first admin login, created at startup if it does not exist
 * @param jwt   how login tokens are signed and how long they last
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @Valid
        @NotNull(message = "app.admin is required")
        Admin admin,

        @Valid
        @NotNull(message = "app.jwt is required")
        Jwt jwt) {

    /**
     * The first admin login. Comes from {@code ADMIN_EMAIL} and {@code ADMIN_PASSWORD}.
     *
     * @param email    the admin's email, used to log in
     * @param password the admin's starting password, stored only as a BCrypt hash
     */
    public record Admin(
            @NotBlank(message = "app.admin.email is required")
            @Pattern(regexp = EMAIL_REGEX, message = "app.admin.email must be an email")
            String email,

            @NotBlank(message = "app.admin.password is required")
            @Pattern(regexp = PASSWORD_REGEX, message = "app.admin.password: " + PASSWORD_MESSAGE)
            String password) {

        /**
         * Hides the password, so it never shows up in logs or error messages.
         *
         * @return the email and a masked password
         */
        @Override
        public String toString() {
            return "Admin[email=" + email + ", password=****]";
        }
    }

    /**
     * Login token settings. Comes from {@code JWT_SECRET} and {@code JWT_EXPIRY_MINUTES}.
     *
     * @param secret        the HS256 signing key; at least 32 characters, because HS256 needs 256 bits
     * @param expiryMinutes how long a token stays valid after login
     */
    public record Jwt(
            @NotBlank(message = "app.jwt.secret is required")
            @Size(min = 32, message = "app.jwt.secret must be at least 32 characters")
            String secret,

            @Min(value = 1, message = "app.jwt.expiry-minutes must be at least 1")
            @Max(value = 1440, message = "app.jwt.expiry-minutes must be at most 1440")
            int expiryMinutes) {

        /**
         * Hides the secret, so it never shows up in logs or error messages.
         *
         * @return the expiry and a masked secret
         */
        @Override
        public String toString() {
            return "Jwt[secret=****, expiryMinutes=" + expiryMinutes + "]";
        }
    }
}
