package com.mindfire.banking.enums;

/**
 * Type of each entry in an account's transaction history.
 *
 * <p>A transfer is recorded as two entries: {@code TRANSFER_OUT} on the sender's
 * account and {@code TRANSFER_IN} on the receiver's account.
 */
public enum TransactionType {

    DEPOSIT(true),
    WITHDRAWAL(false),
    TRANSFER_IN(true),
    TRANSFER_OUT(false);

    private final boolean credit;

    TransactionType(boolean credit) {
        this.credit = credit;
    }

    /**
     * Tells whether this type adds money to the account.
     *
     * @return {@code true} for DEPOSIT and TRANSFER_IN
     */
    public boolean isCredit() {
        return credit;
    }
}
