package com.mindfire.leave.employee.dto.request;

import com.mindfire.leave.employee.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.mindfire.leave.employee.util.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.leave.employee.util.ValidationPatterns.NAME_REGEX;
import static com.mindfire.leave.employee.util.ValidationPatterns.PHONE_REGEX;

/**
 * Body for changing an employee. It replaces all of these values, so the client sends every one.
 *
 * @param firstName    the first name
 * @param lastName     the last name
 * @param email        the email address, stored in lowercase
 * @param phone        a 10-digit Indian mobile number
 * @param role         what the person may do
 * @param departmentId the department the person works in
 * @param managerId    the person's manager, or {@code null} for none
 */
public record UpdateEmployeeRequest(

        @Schema(example = "Asha")
        @NotBlank(message = "First name is required")
        @Pattern(regexp = NAME_REGEX, message = "First name must be 2-50 letters, spaces, dots or apostrophes")
        String firstName,

        @Schema(example = "Rao")
        @NotBlank(message = "Last name is required")
        @Pattern(regexp = NAME_REGEX, message = "Last name must be 2-50 letters, spaces, dots or apostrophes")
        String lastName,

        @Schema(example = "asha.rao@example.com")
        @NotBlank(message = "Email is required")
        @Size(max = 100, message = "Email must be at most 100 characters")
        @Pattern(regexp = EMAIL_REGEX, message = "Email is not valid")
        String email,

        @Schema(example = "9000000100")
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = PHONE_REGEX, message = "Phone must be 10 digits starting with 6, 7, 8 or 9")
        String phone,

        @Schema(example = "EMPLOYEE")
        @NotNull(message = "Role is required")
        Role role,

        @Schema(example = "1")
        @NotNull(message = "Department is required")
        Long departmentId,

        @Schema(example = "1")
        Long managerId) {

    /**
     * Hides the personal data, which a record's own {@code toString} would print.
     *
     * @return the request with personal data masked
     */
    @Override
    public String toString() {
        return "UpdateEmployeeRequest[personal data=***]";
    }
}
