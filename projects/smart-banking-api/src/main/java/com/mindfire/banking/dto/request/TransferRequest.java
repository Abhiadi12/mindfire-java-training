package com.mindfire.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_REGEX;

/**
 * Body of {@code POST /api/v1/transfers}.
 *
 * <p>
 * "Both accounts must be different" involves two fields, so it is checked in the service.
 *
 * @param fromAccountNumber the account the money leaves
 * @param toAccountNumber   the account the money goes to
 * @param amount            the amount, at least 0.01 with at most 2 decimal places
 */
public record TransferRequest(

        @Schema(description = "Account the money leaves", example = "MFB0000000001")
        @NotBlank(message = "From account number is required")
        @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
        String fromAccountNumber,

        @Schema(description = "Account the money goes to", example = "MFB0000000002")
        @NotBlank(message = "To account number is required")
        @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
        String toAccountNumber,

        @Schema(description = "Amount of money", example = "500.00")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        @Digits(integer = 13, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount) {
}
