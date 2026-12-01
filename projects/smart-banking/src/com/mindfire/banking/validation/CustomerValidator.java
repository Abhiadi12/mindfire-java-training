package com.mindfire.banking.validation;

import static com.mindfire.banking.validation.ValidationPatterns.EMAIL_REGEX;
import static com.mindfire.banking.validation.ValidationPatterns.NAME_REGEX;
import static com.mindfire.banking.validation.ValidationPatterns.PHONE_REGEX;

import com.mindfire.banking.dto.CreateCustomerRequest;
import com.mindfire.banking.exception.BadInputException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Checks the format of customer details before a customer is created.
 * It collects every problem and reports them together.
 */
public class CustomerValidator {

    /**
     * Checks name, email and phone.
     *
     * @param request the details typed by the user
     * @throws BadInputException if one or more fields are invalid
     */
    public void validate(CreateCustomerRequest request) {
        List<String> errors = new ArrayList<>();

        if (!matches(NAME_REGEX, request.fullName())) {
            errors.add("Name must contain only letters and spaces (2-50 characters)");
        }
        if (!matches(EMAIL_REGEX, request.email())) {
            errors.add("Email is not valid");
        }
        if (!matches(PHONE_REGEX, request.phone())) {
            errors.add("Phone must be 10 digits starting with 6-9");
        }

        if (!errors.isEmpty()) {
            throw new BadInputException(errors);
        }
    }

    /**
     * Checks one value against a pattern. A missing value never matches.
     */
    private boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value.strip()).matches();
    }
}
