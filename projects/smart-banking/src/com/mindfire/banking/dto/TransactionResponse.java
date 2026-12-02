package com.mindfire.banking.dto;

import com.mindfire.banking.entity.Transaction;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction details sent back to the controller.
 *
 * @param transactionId             id of the transaction, for example "TXN-2"
 * @param accountNumber             account the transaction belongs to
 * @param type                      deposit, withdrawal, transfer in or transfer out
 * @param status                    SUCCESS or FAILED
 * @param amount                    amount of money
 * @param balanceAfter              account balance after the transaction
 * @param timestamp                 when it happened
 * @param referenceId               transfer reference, or null if it is not a transfer
 * @param counterpartyAccountNumber the other account in a transfer, or null
 * @param failureReason             why it failed, or null for SUCCESS
 */
public record TransactionResponse(String transactionId, String accountNumber, TransactionType type,
                                  TransactionStatus status, BigDecimal amount, BigDecimal balanceAfter,
                                  LocalDateTime timestamp, String referenceId,
                                  String counterpartyAccountNumber, String failureReason) {

    /**
     * Copies the fields the controller needs. The account number is passed in because
     * the transaction only stores the internal account id.
     *
     * @param transaction   the entity
     * @param accountNumber the account number to show
     * @return the response
     */
    public static TransactionResponse from(Transaction transaction, String accountNumber) {
        return new TransactionResponse(transaction.getId(), accountNumber, transaction.getType(),
                transaction.getStatus(), transaction.getAmount(), transaction.getBalanceAfter(),
                transaction.getTimestamp(), transaction.getReferenceId(),
                transaction.getCounterpartyAccountNumber(),
                transaction.getFailureReason().orElse(null));
    }
}
