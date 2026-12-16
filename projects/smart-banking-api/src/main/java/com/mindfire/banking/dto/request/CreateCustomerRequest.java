package com.mindfire.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import static com.mindfire.banking.util.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.NAME_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.PASSWORD_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.PASSWORD_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.PHONE_REGEX;

/**
 * Body of {@code POST /api/v1/customers}.
 *
 * @param fullName the customer's full name
 * @param email    the email address, stored in lowercase
 * @param phone    a 10-digit Indian mobile number
 * @param password the starting password for the customer's login, stored only as a BCrypt hash
 */
public record CreateCustomerRequest(

        @Schema(example = "Asha Rao")
        @NotBlank(message = "Full name is required")
        @Pattern(regexp = NAME_REGEX, message = "Full name must be 2-50 letters, spaces, dots or apostrophes")
        String fullName,

        @Schema(example = "asha.rao@example.com")
        @NotBlank(message = "Email is required")
        @Pattern(regexp = EMAIL_REGEX, message = "Email is not valid")
        String email,

        @Schema(description = "10-digit Indian mobile number", example = "9876543210")
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = PHONE_REGEX, message = "Phone must be 10 digits starting with 6, 7, 8 or 9")
        String phone,

        @Schema(description = "Starting password for the customer's login", example = "Asha@2026")
        @NotBlank(message = "Password is required")
        @Pattern(regexp = PASSWORD_REGEX, message = PASSWORD_MESSAGE)
        String password) {

    /**
     * Hides the email, phone and password, which a record's default {@code toString} would print.
     *
     * @return the request with personal data masked
     */
    @Override
    public String toString() {
        return "CreateCustomerRequest[fullName=" + fullName + ", email=***, phone=***, password=***]";
    }
}
