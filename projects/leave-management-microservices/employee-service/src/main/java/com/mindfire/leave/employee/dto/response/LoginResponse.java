package com.mindfire.leave.employee.dto.response;

/**
 * The result of a login or a refresh.
 *
 * @param token        the access token to send as {@code Authorization: Bearer <token>}
 * @param refreshToken gets a new access token, works once
 * @param role         EMPLOYEE, MANAGER or ADMIN
 */
public record LoginResponse(String token, String refreshToken, String role) {

    /**
     * Hides the tokens, which a record's own {@code toString} would print.
     *
     * @return the response with the tokens masked
     */
    @Override
    public String toString() {
        return "LoginResponse[token=***, refreshToken=***, role=" + role + "]";
    }
}
