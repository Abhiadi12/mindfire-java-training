package com.mindfire.banking.exception;

/**
 * Thrown when something that must be unique already exists, for example a
 * customer's email.
 */
public class DuplicateResourceException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     *
     * @param resource what kind of thing, for example "Customer"
     * @param field    which field must be unique, for example "email"
     * @param value    the value that is already taken
     */
    public DuplicateResourceException(String resource, String field, String value) {
        super(resource + " already exists with " + field + ": " + value);
    }
}
