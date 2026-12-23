package com.mindfire.employee_leave_api.exception;

/**
 * Thrown when a valid request breaks a leave rule, for example not enough leave balance or
 * dates that overlap another request. Returns HTTP 422.
 */
public class BusinessRuleException extends LeaveAppException {

    /**
     * Creates the exception.
     *
     * @param message which rule was broken
     */
    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
    }
}
