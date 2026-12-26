package com.mindfire.leave.employee.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.mindfire.leave.employee.util.ValidationPatterns.EMAIL_REGEX;

/**
 * Body for creating an admin. There is no password in it, because every admin starts with the
 * default one.
 *
 * @param name  the full name
 * @param email the email address, stored in lowercase
 */
public record CreateAdminRequest(

        @Schema(example = "Rahul Jain")
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @Schema(example = "rahul.jain@example.com")
        @NotBlank(message = "Email is required")
        @Size(max = 100, message = "Email must be at most 100 characters")
        @Pattern(regexp = EMAIL_REGEX, message = "Email is not valid")
        String email) {

    /**
     * Hides the personal data, which a record's own {@code toString} would print.
     *
     * @return the request with personal data masked
     */
    @Override
    public String toString() {
        return "CreateAdminRequest[personal data=***]";
    }
}
