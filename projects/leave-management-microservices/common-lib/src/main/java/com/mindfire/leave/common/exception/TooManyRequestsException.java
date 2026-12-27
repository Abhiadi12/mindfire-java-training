package com.mindfire.leave.common.exception;

/** Thrown when an endpoint is called too often in a short time. Returns HTTP 429. */
public class TooManyRequestsException extends LeaveAppException {

    /**
     * Creates the exception.
     *
     * @param message what the client should do
     */
    public TooManyRequestsException(String message) {
        super(ErrorCode.TOO_MANY_REQUESTS, message);
    }
}
