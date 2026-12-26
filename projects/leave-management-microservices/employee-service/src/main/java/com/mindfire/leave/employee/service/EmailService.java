package com.mindfire.leave.employee.service;

/** Sends emails. */
public interface EmailService {

    /**
     * Sends a new employee their first password, in the background. A failed email is only logged.
     *
     * @param employeeId the employee id, for the log
     * @param to         the email address
     * @param firstName  the person's first name
     * @param password   the password, before hashing
     */
    void sendPassword(Long employeeId, String to, String firstName, String password);
}
