package com.mindfire.employee_leave_api.exception;

/**
 * Thrown when the input passes field validation but still makes no sense, for example a
 * {@code from} date after the {@code to} date in a search. Returns HTTP 400.
 */
public class BadInputException extends LeaveAppException {

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the input
     */
    public BadInputException(String message) {
        super(ErrorCode.BAD_INPUT, message);
    }
}
