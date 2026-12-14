package com.mindfire.banking.exception;

/**
 * Thrown when the input passes field validation but still makes no sense, for example a
 * transfer to the same account. Returns HTTP 400.
 */
public class BadInputException extends BankingException {

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the input
     */
    public BadInputException(String message) {
        super(ErrorCode.BAD_INPUT, message);
    }
}
