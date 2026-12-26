package com.mindfire.leave.employee.service;

/** Sends emails. */
public interface EmailService {

    /**
     * Sends a new employee their first password.
     *
     * @param to        the email address
     * @param firstName the person's first name
     * @param password  the password, before hashing
     */
    void sendPassword(String to, String firstName, String password);
}
