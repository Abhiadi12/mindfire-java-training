package com.mindfire.banking.dto.response;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One transaction sent back to the client, like a line on a bank statement.
 *
 * @param referenceId   the receipt number of the transaction
 * @param accountNumber the account the money moved on
 * @param type          what kind of movement it was
 * @param status        whether it succeeded or was refused
 * @param amount        the amount moved
 * @param balanceAfter  the balance right after this transaction
 * @param createdAt     when it happened
 */
public record TransactionResponse(String referenceId, String accountNumber, TransactionType type,
                                  TransactionStatus status, BigDecimal amount, BigDecimal balanceAfter,
                                  LocalDateTime createdAt) {

    /**
     * Copies a record into a response. The account number is passed in because the record
     * only stores the internal account id.
     *
     * @param transactionRecord the record
     * @param accountNumber     the account number
     * @return the response
     */
    public static TransactionResponse from(TransactionRecord transactionRecord, String accountNumber) {
        return new TransactionResponse(transactionRecord.getReferenceId(), accountNumber,
                transactionRecord.getType(), transactionRecord.getStatus(), transactionRecord.getAmount(),
                transactionRecord.getBalanceAfter(), transactionRecord.getCreatedAt());
    }
}
