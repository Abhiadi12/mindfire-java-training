package com.mindfire.banking.exception;

/**
 * Base class for every business error in the app, such as bad input or a
 * missing customer.
 *
 * <p>
 * It is unchecked (extends RuntimeException), so methods do not need to declare
 * it.
 * The controller catches only this type and shows the message to the user.
 */
public class BankingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message for the user.
     *
     * @param message what went wrong
     */
    public BankingException(String message) {
        super(message);
    }
}
