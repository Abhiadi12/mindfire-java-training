package com.mindfire.leave.employee.service;

import com.mindfire.leave.employee.dto.request.LoginRequest;
import com.mindfire.leave.employee.dto.request.RefreshTokenRequest;
import com.mindfire.leave.employee.dto.response.LoginResponse;

/** Logs people in and out. */
public interface AuthService {

    /**
     * Checks the email and password.
     *
     * @param request the login details
     * @return the tokens and the role
     */
    LoginResponse login(LoginRequest request);

    /**
     * Gives new tokens without asking for the password.
     *
     * @param request the refresh token
     * @return the new tokens and the role
     */
    LoginResponse refresh(RefreshTokenRequest request);

    /**
     * Ends the login.
     *
     * @param request the refresh token
     */
    void logout(RefreshTokenRequest request);
}
