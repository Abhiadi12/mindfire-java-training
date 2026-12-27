package com.mindfire.leave.employee.service;

/** Creates login tokens. */
public interface TokenService {

    /**
     * Creates a signed token.
     *
     * @param userId   the employee id or admin id
     * @param role     EMPLOYEE, MANAGER or ADMIN
     * @param tenantId the company, or {@code null} for an admin
     * @return the token
     */
    String createToken(Long userId, String role, Long tenantId);
}
