package com.mindfire.employee_leave_api.exception;

import lombok.Getter;

/**
 * Parent of all exceptions this application throws on purpose.
 *
 * <p>
 * Each subclass carries an {@link ErrorCode}, so the global handler can turn any of them into
 * the right HTTP response with a single method.
 */
@Getter
public abstract class LeaveAppException extends RuntimeException {

    private final ErrorCode errorCode;

    /**
     * Creates the exception.
     *
     * @param errorCode the kind of error, which also decides the HTTP status
     * @param message   a short message that is safe to show to the client
     */
    protected LeaveAppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
