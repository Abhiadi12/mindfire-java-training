package com.mindfire.banking.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Settings under {@code banking.*} in {@code application.yml}, loaded into a typed object.
 *
 * <p>
 * Validated at startup, so a missing or wrong bank code stops the app right away.
 *
 * @param bankCode the code of the bank that owns new accounts, for example {@code MFB}
 */
@Validated
@ConfigurationProperties(prefix = "banking")
public record BankingProperties(
        @NotBlank(message = "banking.bank-code is required")
        @Pattern(regexp = "^[A-Z]{3}$", message = "banking.bank-code must be 3 capital letters")
        String bankCode) {
}
