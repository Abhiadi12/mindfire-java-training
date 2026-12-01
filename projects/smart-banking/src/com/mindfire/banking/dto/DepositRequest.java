package com.mindfire.banking.dto;

import java.math.BigDecimal;

/**
 * Details needed to deposit money, passed from the controller to the service.
 *
 * @param accountNumber the account to put money into
 * @param amount        how much to deposit
 */
public record DepositRequest(String accountNumber, BigDecimal amount) {
}
