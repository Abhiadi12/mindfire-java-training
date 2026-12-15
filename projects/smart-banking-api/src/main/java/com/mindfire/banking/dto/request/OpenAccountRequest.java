package com.mindfire.banking.dto.request;

import com.mindfire.banking.enums.AccountType;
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

        @NotNull(message = "Customer id is required")
        @Positive(message = "Customer id must be a positive number")
        Long customerId,

        @NotNull(message = "Account type is required")
        AccountType accountType,

        @NotNull(message = "Opening balance is required")
        @DecimalMin(value = "0.00", message = "Opening balance cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Opening balance can have at most 2 decimal places")
        BigDecimal openingBalance) {
}
