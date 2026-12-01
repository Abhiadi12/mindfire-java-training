package com.mindfire.banking.dto;

import java.math.BigDecimal;

/**
 * Details needed to withdraw money, passed from the controller to the service.
 *
 * @param accountNumber the account to take money from
 * @param amount        how much to withdraw
 */
public record WithdrawRequest(String accountNumber, BigDecimal amount) {
}
