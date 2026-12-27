package com.mindfire.leave.employee.service;

import com.mindfire.leave.employee.entity.RefreshToken;

/** Creates, uses and cancels refresh tokens. */
public interface RefreshTokenService {

    /**
     * Creates the first refresh token of a login.
     *
     * @param userId   the employee id or admin id
     * @param tenantId the company, or {@code null} for an admin
     * @return the token for the client
     */
    String create(Long userId, Long tenantId);

    /**
     * Uses a token. Each token works only once.
     *
     * @param token the token from the client
     * @return its row, which says who it belongs to
     */
    RefreshToken use(String token);

    /**
     * Creates the next token of the same login. It ends at the same time as the old one.
     *
     * @param old the token that was just used
     * @return the token for the client
     */
    String createNext(RefreshToken old);

    /**
     * Cancels a token. Does nothing if it is unknown.
     *
     * @param token the token from the client
     */
    void cancel(String token);
}
