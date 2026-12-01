package com.mindfire.banking.exception;

/**
 * Thrown when money is moved in or out of an account that is not ACTIVE.
 */
public class AccountClosedException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     * @param accountNumber the account that cannot be used
     */
    public AccountClosedException(String accountNumber) {
        super("Account " + accountNumber + " is closed and cannot be used for transactions");
    }
}
