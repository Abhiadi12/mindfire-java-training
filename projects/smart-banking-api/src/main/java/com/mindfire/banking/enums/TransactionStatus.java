package com.mindfire.banking.enums;

/**
 * Outcome of a transaction.
 *
 * <p>Only {@code SUCCESS} entries changed the account balance. {@code FAILED} entries are kept
 * so the history shows what the customer tried and why it was refused.
 */
public enum TransactionStatus {
    SUCCESS,
    FAILED
}
