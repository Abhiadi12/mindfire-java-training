package com.mindfire.banking.exception;

/**
 * Thrown when a valid request breaks a banking rule, for example a withdrawal below the
 * minimum balance or a deposit into a closed account. Returns HTTP 422.
 */
public class BusinessRuleException extends BankingException {

    /**
     * Creates the exception.
     *
     * @param message which rule was broken
     */
    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
    }
}
