package com.mindfire.banking.dto;

import java.math.BigDecimal;

/**
 * Details needed to move money between two accounts, passed from the controller to the service.
 *
 * @param fromAccountNumber the account money leaves
 * @param toAccountNumber   the account money goes to
 * @param amount            how much to transfer
 */
public record TransferRequest(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
}
