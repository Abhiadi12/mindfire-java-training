package com.mindfire.leave.employee.dto.response;

/**
 * Who logged in. The token is added in the next part.
 *
 * @param id   the employee id or admin id
 * @param role EMPLOYEE, MANAGER or ADMIN
 */
public record LoginResponse(Long id, String role) {
}
