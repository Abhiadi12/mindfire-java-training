package com.mindfire.employee_leave_api.exception;

/**
 * Thrown when a requested record does not exist. Returns HTTP 404.
 */
public class ResourceNotFoundException extends LeaveAppException {

    /**
     * Builds a message like {@code Employee not found with id: 5}.
     *
     * @param resourceName the kind of record, for example {@code Employee}
     * @param fieldName    the field used to search, for example {@code id}
     * @param fieldValue   the value that was not found
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCode.RESOURCE_NOT_FOUND,
                "%s not found with %s: %s".formatted(resourceName, fieldName, fieldValue));
    }
}
