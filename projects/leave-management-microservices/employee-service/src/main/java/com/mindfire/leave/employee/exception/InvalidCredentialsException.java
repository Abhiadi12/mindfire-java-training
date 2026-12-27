package com.mindfire.leave.employee.exception;

import com.mindfire.leave.common.exception.ErrorCode;
import com.mindfire.leave.common.exception.LeaveAppException;

/** Thrown when a login fails (401). The message never says which part was wrong. */
public class InvalidCredentialsException extends LeaveAppException {

    /** Creates the exception with the fixed message. */
    public InvalidCredentialsException() {
        super(ErrorCode.UNAUTHORIZED, "Wrong company code, email or password");
    }
}
