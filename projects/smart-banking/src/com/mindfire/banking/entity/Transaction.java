package com.mindfire.banking.entity;

import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.util.MoneyUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * One line in an account's history. All fields are final, so it never changes
 * once created.
 *
 * <p>
 * A transfer creates two transactions: TRANSFER_OUT for the sender and
 * TRANSFER_IN
 * for the receiver. Both have the same referenceId.
 */
public final class Transaction {

    private final String id;
    private final String accountId;
    private final TransactionType type;
    private final TransactionStatus status;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final String referenceId;
    private final String counterpartyAccountNumber;
    private final String failureReason;
    private final LocalDateTime timestamp;

    /**
     * Creates a transaction after checking its values.
     * Use {@link #success} or {@link #failed} instead of calling this directly.
     *
     * @throws IllegalArgumentException if a value is invalid
     */
    private Transaction(String id, String accountId, TransactionType type, TransactionStatus status,
            BigDecimal amount, BigDecimal balanceAfter, String referenceId,
            String counterpartyAccountNumber, String failureReason, LocalDateTime timestamp) {
        requireText(id, "id");
        requireText(accountId, "account id");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");

        if (isTransferType(type)) {
            requireText(referenceId, "reference id");
            requireText(counterpartyAccountNumber, "counterparty account number");
        } else if (referenceId != null || counterpartyAccountNumber != null) {
            throw new IllegalArgumentException(type + " cannot have transfer details");
        }

        boolean hasReason = failureReason != null && !failureReason.isBlank();
        if (status == TransactionStatus.FAILED && !hasReason) {
            throw new IllegalArgumentException("A FAILED transaction needs a failure reason");
        }
        if (status != TransactionStatus.FAILED && failureReason != null) {
            throw new IllegalArgumentException("Only a FAILED transaction can have a failure reason");
        }

        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.status = status;
        this.amount = MoneyUtils.requirePositive(amount, "amount");
        this.balanceAfter = MoneyUtils.normalize(balanceAfter, "balance after");
        this.referenceId = referenceId;
        this.counterpartyAccountNumber = counterpartyAccountNumber;
        this.failureReason = failureReason;
        this.timestamp = timestamp;
    }

    /**
     * Creates a SUCCESS transaction.
     * Pass null for referenceId and counterpartyAccountNumber when it is not a
     * transfer.
     *
     * @return the new transaction
     */
    public static Transaction success(String id, String accountId, TransactionType type, BigDecimal amount,
            BigDecimal balanceAfter, String referenceId,
            String counterpartyAccountNumber, LocalDateTime timestamp) {
        return new Transaction(id, accountId, type, TransactionStatus.SUCCESS, amount, balanceAfter,
                referenceId, counterpartyAccountNumber, null, timestamp);
    }

    /**
     * Creates a FAILED transaction. The balance stays the same because no money
     * moved.
     * Pass null for referenceId and counterpartyAccountNumber when it is not a
     * transfer.
     *
     * @return the new transaction
     */
    public static Transaction failed(String id, String accountId, TransactionType type, BigDecimal amount,
            BigDecimal currentBalance, String referenceId,
            String counterpartyAccountNumber, String reason, LocalDateTime timestamp) {
        return new Transaction(id, accountId, type, TransactionStatus.FAILED, amount, currentBalance,
                referenceId, counterpartyAccountNumber, reason, timestamp);
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getCounterpartyAccountNumber() {
        return counterpartyAccountNumber;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the failure reason, if there is one.
     *
     * @return the reason, or empty for SUCCESS
     */
    public Optional<String> getFailureReason() {
        return Optional.ofNullable(failureReason);
    }

    /**
     * Checks if this transaction is part of a transfer.
     *
     * @return true for TRANSFER_IN and TRANSFER_OUT
     */
    public boolean isTransfer() {
        return isTransferType(type);
    }

    /**
     * Two transactions are the same when their ids match.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Transaction other))
            return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", type=" + type + ", status=" + status
                + ", amount=" + amount + ", balanceAfter=" + balanceAfter + "}";
    }

    /**
     * Checks if the given type is TRANSFER_IN or TRANSFER_OUT.
     */
    private static boolean isTransferType(TransactionType type) {
        return type == TransactionType.TRANSFER_IN || type == TransactionType.TRANSFER_OUT;
    }

    /**
     * Throws an error if the text is null or empty.
     */
    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Transaction " + field + " must not be blank");
        }
    }
}
