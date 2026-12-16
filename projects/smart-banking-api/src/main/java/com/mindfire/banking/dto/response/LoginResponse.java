package com.mindfire.banking.dto.response;

import com.mindfire.banking.enums.Role;

/**
 * The result of a successful login.
 *
 * @param accessToken      the JWT to send as {@code Authorization: Bearer <token>}
 * @param tokenType        always {@code Bearer}
 * @param expiresInSeconds how long the token stays valid
 * @param role             the user's role
 */
public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, Role role) {
}
