package com.mindfire.banking.dto;

import java.math.BigDecimal;

/**
 * Result of a transfer, sent back to the controller.
 *
 * @param referenceId           shared by both transactions of the transfer, for example "TRF-1"
 * @param fromAccountNumber     the account money left
 * @param toAccountNumber       the account money went to
 * @param amount                how much was transferred
 * @param fromBalanceAfter      the sender's balance after the transfer
 */
public record TransferResponse(String referenceId, String fromAccountNumber, String toAccountNumber,
                               BigDecimal amount, BigDecimal fromBalanceAfter) {
}
