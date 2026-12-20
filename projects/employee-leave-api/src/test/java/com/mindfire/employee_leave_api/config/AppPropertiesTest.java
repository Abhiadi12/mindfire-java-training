package com.mindfire.employee_leave_api.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Plain unit tests for the validation rules on {@link AppProperties}.
 *
 * <p>
 * No Spring here: a Bean Validation {@link Validator} checks the record directly, the same rules
 * Spring runs at startup. Fast, and each wrong value is tested on its own.
 */
class AppPropertiesTest {

    private static final String VALID_SECRET = "a-test-secret-that-is-32-chars-x";

    private static ValidatorFactory factory;
    private static Validator validator;

    /** Builds one validator for all tests; it is thread-safe and costly to create. */
    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /** Releases the validator factory. */
    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    /** Correct settings pass with no violations. */
    @Test
    void validSettingsHaveNoViolations() {
        AppProperties properties = properties("admin@leave.local", "Admin@12345", VALID_SECRET, 30);

        assertThat(validator.validate(properties)).isEmpty();
    }

    /** A 31-character secret is one short of what HS256 needs. */
    @Test
    void secretShorterThan32CharactersFails() {
        AppProperties properties = properties("admin@leave.local", "Admin@12345", "x".repeat(31), 30);

        assertThat(messages(validator.validate(properties)))
                .containsExactly("app.jwt.secret must be at least 32 characters");
    }

    /** An empty secret, for example {@code JWT_SECRET=} in the environment, fails. */
    @Test
    void blankSecretFails() {
        AppProperties properties = properties("admin@leave.local", "Admin@12345", "", 30);

        assertThat(messages(validator.validate(properties)))
                .contains("app.jwt.secret is required");
    }

    /** Expiry must stay between 1 and 1440 minutes. */
    @Test
    void expiryOutsideOneToOneDayFails() {
        assertThat(messages(validator.validate(properties("admin@leave.local", "Admin@12345", VALID_SECRET, 0))))
                .containsExactly("app.jwt.expiry-minutes must be at least 1");
        assertThat(messages(validator.validate(properties("admin@leave.local", "Admin@12345", VALID_SECRET, 1441))))
                .containsExactly("app.jwt.expiry-minutes must be at most 1440");
    }

    /** The admin login must be an email address. */
    @Test
    void adminEmailThatIsNotAnEmailFails() {
        AppProperties properties = properties("admin", "Admin@12345", VALID_SECRET, 30);

        assertThat(messages(validator.validate(properties)))
                .containsExactly("app.admin.email must be an email");
    }

    /** A password with no digit is too weak. */
    @Test
    void weakAdminPasswordFails() {
        AppProperties properties = properties("admin@leave.local", "password", VALID_SECRET, 30);

        assertThat(messages(validator.validate(properties)))
                .singleElement().asString().startsWith("app.admin.password:");
    }

    /** {@code @Valid} makes the validator check inside nested records; a missing section fails. */
    @Test
    void missingSectionFails() {
        AppProperties properties = new AppProperties(null, null);

        assertThat(messages(validator.validate(properties)))
                .containsExactlyInAnyOrder("app.admin is required", "app.jwt is required");
    }

    /** {@code toString} never prints the password or the secret. */
    @Test
    void toStringMasksSecrets() {
        AppProperties properties = properties("admin@leave.local", "Admin@12345", VALID_SECRET, 30);

        assertThat(properties.toString())
                .doesNotContain("Admin@12345")
                .doesNotContain(VALID_SECRET)
                .contains("****");
    }

    /**
     * Builds settings from the four values the tests change.
     *
     * @param email         admin email
     * @param password      admin password
     * @param secret        JWT secret
     * @param expiryMinutes JWT expiry
     * @return the settings record
     */
    private static AppProperties properties(String email, String password, String secret, int expiryMinutes) {
        return new AppProperties(
                new AppProperties.Admin(email, password),
                new AppProperties.Jwt(secret, expiryMinutes));
    }

    /**
     * Keeps only the messages, which are easier to compare than violation objects.
     *
     * @param violations what the validator found
     * @return the message of each violation
     */
    private static Set<String> messages(Set<ConstraintViolation<AppProperties>> violations) {
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }
}
