package com.mindfire.leave.employee.dto.response;

/**
 * The result of a login.
 *
 * @param token the token to send as {@code Authorization: Bearer <token>}
 * @param role  EMPLOYEE, MANAGER or ADMIN
 */
public record LoginResponse(String token, String role) {

    /**
     * Hides the token, which a record's own {@code toString} would print.
     *
     * @return the response with the token masked
     */
    @Override
    public String toString() {
        return "LoginResponse[token=***, role=" + role + "]";
    }
}
