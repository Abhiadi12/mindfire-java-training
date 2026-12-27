package com.mindfire.leave.employee.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Body for refresh and logout.
 *
 * @param refreshToken the refresh token from the last login or refresh
 */
public record RefreshTokenRequest(

        @NotBlank(message = "Refresh token is required")
        String refreshToken) {

    /**
     * Hides the token, which a record's own {@code toString} would print.
     *
     * @return the request with the token masked
     */
    @Override
    public String toString() {
        return "RefreshTokenRequest[refreshToken=***]";
    }
}
