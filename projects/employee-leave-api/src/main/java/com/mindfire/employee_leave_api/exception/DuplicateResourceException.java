package com.mindfire.employee_leave_api.exception;

/**
 * Thrown when a value that must be unique is already taken. Returns HTTP 409.
 *
 * <p>
 * The value itself is not put in the message, because the message is logged and the value
 * may be personal data such as a phone number.
 */
public class DuplicateResourceException extends LeaveAppException {

    /**
     * Builds a message like {@code Employee with this email already exists}.
     *
     * @param resourceName the kind of record, for example {@code Employee}
     * @param fieldName    the unique field, for example {@code email}
     */
    public DuplicateResourceException(String resourceName, String fieldName) {
        super(ErrorCode.DUPLICATE_RESOURCE,
                "%s with this %s already exists".formatted(resourceName, fieldName));
    }
}
