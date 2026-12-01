package com.mindfire.banking.enums;

/**
 * Lifecycle state of an account.
 *
 * <p>
 * Each state decides whether money can move.
 * ACTIVE allows deposits, withdrawals and transfers. CLOSED does not.
 */
public enum AccountStatus {

    ACTIVE(true),
    CLOSED(false);

    private final boolean transactionsAllowed;

    AccountStatus(boolean transactionsAllowed) {
        this.transactionsAllowed = transactionsAllowed;
    }

    /**
     * Tells whether deposits, withdrawals and transfers are permitted in this
     * state.
     *
     * @return {@code true} only for states where money may move
     */
    public boolean allowsTransactions() {
        return transactionsAllowed;
    }
}
