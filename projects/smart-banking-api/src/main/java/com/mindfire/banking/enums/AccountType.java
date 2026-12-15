package com.mindfire.banking.enums;

import java.math.BigDecimal;

/**
 * Kinds of account the bank offers.
 *
 * <p>
 * Each type carries its own rules as data, so services ask the type
 * (for example {@code type.getMinimumBalance()}) instead of branching on it.
 * Stored in the database by name, for example {@code SAVINGS}.
 */
public enum AccountType {

    SAVINGS("Savings Account", new BigDecimal("1000.00")),
    CURRENT("Current Account", new BigDecimal("0.00"));

    private final String displayName;
    private final BigDecimal minimumBalance;

    AccountType(String displayName, BigDecimal minimumBalance) {
        this.displayName = displayName;
        this.minimumBalance = minimumBalance;
    }

    /**
     * Returns the human-readable name used in messages.
     *
     * @return display name, for example "Savings Account"
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the lowest balance this account type may hold, at opening and after any
     * withdrawal or transfer.
     *
     * @return the minimum balance
     */
    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }
}
