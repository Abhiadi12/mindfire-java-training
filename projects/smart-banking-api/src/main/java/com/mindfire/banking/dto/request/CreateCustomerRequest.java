package com.mindfire.banking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import static com.mindfire.banking.util.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.NAME_REGEX;
import static com.mindfire.banking.util.ValidationPatterns.PHONE_REGEX;

/**
 * Body of {@code POST /api/v1/customers}.
 *
 * @param fullName the customer's full name
 * @param email    the email address, stored in lowercase
 * @param phone    a 10-digit Indian mobile number
 */
public record CreateCustomerRequest(

        @NotBlank(message = "Full name is required")
        @Pattern(regexp = NAME_REGEX, message = "Full name must be 2-50 letters, spaces, dots or apostrophes")
        String fullName,

        @NotBlank(message = "Email is required")
        @Pattern(regexp = EMAIL_REGEX, message = "Email is not valid")
        String email,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = PHONE_REGEX, message = "Phone must be 10 digits starting with 6, 7, 8 or 9")
        String phone) {
}
