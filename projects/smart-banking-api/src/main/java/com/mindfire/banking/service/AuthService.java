package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.LoginRequest;
import com.mindfire.banking.dto.response.LoginResponse;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Logs users in and out.
 */
public interface AuthService {

    /**
     * Checks the username and password and returns a new token.
     *
     * @param request the username and password
     * @return the token and its details
     */
    LoginResponse login(LoginRequest request);

    /**
     * Logs a token out, so it is refused from now on even before it expires.
     *
     * @param jwt the caller's current token
     */
    void logout(Jwt jwt);
}
