package com.mindfire.banking.dto.request;

import com.mindfire.banking.enums.AccountType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the validation annotations on the request records with a plain Bean Validation
 * {@link Validator}. No Spring is started, so these tests run in milliseconds.
 */
class RequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    /**
     * Builds one validator for every test in the class.
     */
    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * Releases the validator factory.
     */
    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    /**
     * A fully valid customer request has no violations.
     */
    @Test
    void validCustomerRequestPasses() {
        assertThat(validator.validate(customerWith("asha@example.com", "9876543210", "Asha@2026"))).isEmpty();
    }

    /**
     * Bad emails are rejected on the email field.
     *
     * @param email a bad email
     */
    @ParameterizedTest
    @ValueSource(strings = {"", "asha", "asha@", "asha@example", "@example.com"})
    void badEmailIsRejected(String email) {
        assertThat(fieldsInError(validator.validate(customerWith(email, "9876543210", "Asha@2026"))))
                .contains("email");
    }

    /**
     * Phones must be 10 digits starting with 6 to 9.
     *
     * @param phone a bad phone number
     */
    @ParameterizedTest
    @ValueSource(strings = {"12345", "5876543210", "98765432101", "98765abcde"})
    void badPhoneIsRejected(String phone) {
        assertThat(fieldsInError(validator.validate(customerWith("asha@example.com", phone, "Asha@2026"))))
                .containsExactly("phone");
    }

    /**
     * Passwords need a letter, a digit, 8 to 64 characters, and printable ASCII only.
     *
     * @param password a bad password
     */
    @ParameterizedTest
    @ValueSource(strings = {"short1", "onlyletters", "12345678", "has space 1", "pässwörd1"})
    void weakPasswordIsRejected(String password) {
        assertThat(fieldsInError(validator.validate(customerWith("asha@example.com", "9876543210", password))))
                .containsExactly("password");
    }

    /**
     * toString never prints personal data or the password.
     */
    @Test
    void customerRequestToStringHidesSecrets() {
        String text = customerWith("asha@example.com", "9876543210", "Asha@2026").toString();

        assertThat(text).contains("Asha Rao").doesNotContain("asha@example.com", "9876543210", "Asha@2026");
    }

    /**
     * Login toString hides the password.
     */
    @Test
    void loginRequestToStringHidesPassword() {
        assertThat(new LoginRequest("asha@example.com", "Asha@2026").toString()).doesNotContain("Asha@2026");
    }

    /**
     * Amounts must be at least 0.01 with at most 2 decimals.
     *
     * @param amount a bad amount
     */
    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-5", "10.001"})
    void badAmountIsRejected(String amount) {
        assertThat(fieldsInError(validator.validate(new AmountRequest(new BigDecimal(amount)))))
                .containsExactly("amount");
    }

    /**
     * Account numbers in a transfer must be 3 capital letters and 10 digits.
     */
    @Test
    void transferNeedsWellFormedAccountNumbers() {
        TransferRequest request = new TransferRequest("mfb0000000001", "MFB12", new BigDecimal("10.00"));

        assertThat(fieldsInError(validator.validate(request)))
                .containsExactlyInAnyOrder("fromAccountNumber", "toAccountNumber");
    }

    /**
     * Opening an account needs a type and a non-negative balance.
     */
    @Test
    void openAccountNeedsTypeAndNonNegativeBalance() {
        OpenAccountRequest request = new OpenAccountRequest(1L, null, new BigDecimal("-1.00"));

        assertThat(fieldsInError(validator.validate(request)))
                .containsExactlyInAnyOrder("accountType", "openingBalance");
    }

    /**
     * A valid account request passes.
     */
    @Test
    void validOpenAccountRequestPasses() {
        assertThat(validator.validate(new OpenAccountRequest(1L, AccountType.CURRENT, BigDecimal.ZERO))).isEmpty();
    }

    /**
     * Builds a customer request with a fixed valid name.
     *
     * @param email    the email
     * @param phone    the phone
     * @param password the password
     * @return the request
     */
    private static CreateCustomerRequest customerWith(String email, String phone, String password) {
        return new CreateCustomerRequest("Asha Rao", email, phone, password);
    }

    /**
     * The names of the fields that failed.
     *
     * @param violations the validation result
     * @param <T>        the request type
     * @return field names
     */
    private static <T> Set<String> fieldsInError(Set<ConstraintViolation<T>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}
