package com.mindfire.leave.employee.exception;

import com.mindfire.leave.common.exception.ErrorCode;
import com.mindfire.leave.common.exception.LeaveAppException;

/** Thrown when a refresh token is unknown, used, cancelled or too old (401). */
public class InvalidRefreshTokenException extends LeaveAppException {

    /** Creates the exception with the fixed message. */
    public InvalidRefreshTokenException() {
        super(ErrorCode.UNAUTHORIZED, "Your login has ended. Please log in again");
    }
}
