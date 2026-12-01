package com.mindfire.banking.exception;

import java.math.BigDecimal;

/**
 * Thrown when taking money out would drop the balance below the account type's minimum.
 */
public class InsufficientFundsException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     * @param balance        current balance
     * @param requested      amount the customer asked for
     * @param minimumBalance lowest balance the account may keep
     */
    public InsufficientFundsException(BigDecimal balance, BigDecimal requested, BigDecimal minimumBalance) {
        super("Insufficient funds: balance " + balance + ", requested " + requested
                + ", minimum balance " + minimumBalance);
    }
}
