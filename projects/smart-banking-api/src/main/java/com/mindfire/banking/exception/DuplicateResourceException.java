package com.mindfire.banking.exception;

/**
 * Thrown when a value that must be unique is already taken. Returns HTTP 409.
 */
public class DuplicateResourceException extends BankingException {

    /**
     * Builds a message like {@code Customer already exists with email: a@b.com}.
     *
     * @param resourceName the kind of record, for example {@code Customer}
     * @param fieldName    the unique field, for example {@code email}
     * @param fieldValue   the value that is already taken
     */
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCode.DUPLICATE_RESOURCE,
                "%s already exists with %s: %s".formatted(resourceName, fieldName, fieldValue));
    }
}
