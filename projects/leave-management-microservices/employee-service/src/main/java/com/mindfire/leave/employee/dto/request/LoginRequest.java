package com.mindfire.leave.employee.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Body for logging in.
 *
 * @param companyCode the company of the employee, left out by an admin
 * @param email       the email address
 * @param password    the password
 */
public record LoginRequest(

        @Schema(example = "MINDFIRE")
        String companyCode,

        @Schema(example = "priya.nair@example.com")
        @NotBlank(message = "Email is required")
        String email,

        @Schema(example = "Test@123")
        @NotBlank(message = "Password is required")
        String password) {

    /**
     * Hides the email and password, which a record's own {@code toString} would print.
     *
     * @return the request with personal data masked
     */
    @Override
    public String toString() {
        return "LoginRequest[companyCode=" + companyCode + ", email=***, password=***]";
    }
}
