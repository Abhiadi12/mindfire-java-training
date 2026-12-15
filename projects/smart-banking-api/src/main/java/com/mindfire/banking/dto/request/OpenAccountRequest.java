package com.mindfire.banking.dto.request;

import com.mindfire.banking.enums.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Body of {@code POST /api/v1/accounts}.
 *
 * <p>
 * The minimum opening balance depends on the account type, so that rule is checked in the
 * service, not here.
 *
 * @param customerId     the customer who will own the account
 * @param accountType    {@code SAVINGS} or {@code CURRENT}
 * @param openingBalance the first deposit, with at most 2 decimal places
 */
public record OpenAccountRequest(

        @Schema(description = "Id of an existing customer", example = "1")
        @NotNull(message = "Customer id is required")
        @Positive(message = "Customer id must be a positive number")
        Long customerId,

        @Schema(example = "SAVINGS")
        @NotNull(message = "Account type is required")
        AccountType accountType,

        @Schema(description = "First deposit; SAVINGS needs at least 1000.00", example = "5000.00")
        @NotNull(message = "Opening balance is required")
        @DecimalMin(value = "0.00", message = "Opening balance cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Opening balance can have at most 2 decimal places")
        BigDecimal openingBalance) {
}
