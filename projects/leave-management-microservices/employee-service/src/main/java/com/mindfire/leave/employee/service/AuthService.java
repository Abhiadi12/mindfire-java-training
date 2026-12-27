package com.mindfire.leave.employee.service;

import com.mindfire.leave.employee.dto.request.LoginRequest;
import com.mindfire.leave.employee.dto.response.LoginResponse;

/** Logs people in. */
public interface AuthService {

    /**
     * Checks the email and password.
     *
     * @param request the login details
     * @return who logged in
     */
    LoginResponse login(LoginRequest request);
}
