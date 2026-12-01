package com.mindfire.banking.exception;

import java.util.List;

/**
 * Thrown when user input breaks a format rule, for example an invalid email.
 * It can carry several problems, so the user sees all of them at once.
 */
public class BadInputException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a single problem.
     *
     * @param message what is wrong
     */
    public BadInputException(String message) {
        super(message);
    }

    /**
     * Creates the exception from several problems, joined with "; ".
     *
     * @param errors one message per problem
     */
    public BadInputException(List<String> errors) {
        super(String.join("; ", errors));
    }
}
