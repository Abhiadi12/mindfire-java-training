package com.mindfire.employee_leave_api.exception;

/**
 * Thrown when a logged-in user asks for data that is not theirs, for example a manager
 * opening an employee outside their team. Returns HTTP 403.
 */
public class ForbiddenException extends LeaveAppException {

    /**
     * Creates the exception.
     *
     * @param message what the user is not allowed to do
     */
    public ForbiddenException(String message) {
        super(ErrorCode.ACCESS_DENIED, message);
    }
}
