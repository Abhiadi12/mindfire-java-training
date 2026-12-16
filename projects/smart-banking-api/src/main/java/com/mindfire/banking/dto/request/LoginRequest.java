package com.mindfire.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /api/v1/auth/login}.
 *
 * <p>
 * Only basic checks here: a wrong password is a 401 from the service, not a 400.
 *
 * @param username the login email
 * @param password the password
 */
public record LoginRequest(

        @Schema(example = "admin@mindfire.bank")
        @NotBlank(message = "Username is required")
        @Size(max = 150, message = "Username must be at most 150 characters")
        String username,

        @Schema(example = "Admin@12345")
        @NotBlank(message = "Password is required")
        @Size(max = 64, message = "Password must be at most 64 characters")
        String password) {

    /**
     * Hides the password, which a record's default {@code toString} would print.
     *
     * @return the request with the password masked
     */
    @Override
    public String toString() {
        return "LoginRequest[username=" + username + ", password=***]";
    }
}
