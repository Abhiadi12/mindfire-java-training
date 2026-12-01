package com.mindfire.banking.exception;

/**
 * Thrown when something the user asked for does not exist, for example an
 * unknown customer id.
 */
public class ResourceNotFoundException extends BankingException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception, for example ("Customer", "CUS-99") gives "Customer not
     * found: CUS-99".
     *
     * @param resource what kind of thing, for example "Customer"
     * @param id       the id or number that was not found
     */
    public ResourceNotFoundException(String resource, String id) {
        super(resource + " not found: " + id);
    }
}
