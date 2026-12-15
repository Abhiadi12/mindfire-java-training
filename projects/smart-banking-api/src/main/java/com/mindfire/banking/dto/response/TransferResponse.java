package com.mindfire.banking.dto.response;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Result of a transfer, as seen by the sender.
 *
 * <p>
 * Only the sender's new balance is included. The receiver's balance belongs to someone else.
 *
 * @param referenceId       the receipt number, shared by both sides of the transfer
 * @param fromAccountNumber the account the money left
 * @param toAccountNumber   the account the money went to
 * @param amount            the amount moved
 * @param fromBalanceAfter  the sender's balance after the transfer
 * @param status            the outcome
 * @param createdAt         when it happened
 */
public record TransferResponse(String referenceId, String fromAccountNumber, String toAccountNumber,
                               BigDecimal amount, BigDecimal fromBalanceAfter, TransactionStatus status,
                               LocalDateTime createdAt) {

    /**
     * Builds the response from the sender's TRANSFER_OUT record.
     *
     * @param transferOut       the TRANSFER_OUT record
     * @param fromAccountNumber the sender's account number
     * @return the response
     */
    public static TransferResponse from(TransactionRecord transferOut, String fromAccountNumber) {
        return new TransferResponse(transferOut.getReferenceId(), fromAccountNumber,
                transferOut.getCounterpartyAccountNumber(), transferOut.getAmount(),
                transferOut.getBalanceAfter(), transferOut.getStatus(), transferOut.getCreatedAt());
    }
}
