package com.mindfire.banking.exception;

/**
 * Thrown when a login has a wrong username or password. Returns HTTP 401.
 *
 * <p>
 * The message is the same for both cases, so nobody can find out which emails have a login.
 */
public class InvalidCredentialsException extends BankingException {

    /**
     * Creates the exception with the standard login error message.
     */
    public InvalidCredentialsException() {
        super(ErrorCode.UNAUTHORIZED, "Invalid username or password");
    }
}
