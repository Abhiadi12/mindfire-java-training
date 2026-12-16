package com.mindfire.banking.exception;

/**
 * Thrown when a logged-in user asks for data that is not theirs, for example another
 * customer's account. Returns HTTP 403.
 */
public class ForbiddenException extends BankingException {

    /**
     * Creates the exception.
     *
     * @param message what the user is not allowed to do
     */
    public ForbiddenException(String message) {
        super(ErrorCode.ACCESS_DENIED, message);
    }
}
