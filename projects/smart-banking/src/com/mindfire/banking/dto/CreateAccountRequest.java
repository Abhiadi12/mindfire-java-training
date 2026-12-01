package com.mindfire.banking.dto;

import com.mindfire.banking.enums.AccountType;
import java.math.BigDecimal;

/**
 * Details needed to open an account, passed from the controller to the service.
 *
 * @param customerId     the customer who will own the account
 * @param type           SAVINGS or CURRENT
 * @param openingBalance first amount put into the account
 */
public record CreateAccountRequest(String customerId, AccountType type, BigDecimal openingBalance) {
}
