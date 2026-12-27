package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.employee.dto.request.LoginRequest;
import com.mindfire.leave.employee.dto.request.RefreshTokenRequest;
import com.mindfire.leave.employee.dto.response.LoginResponse;
import com.mindfire.leave.employee.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for logging in and out. Only handles HTTP; the rules are in the service. */
@Tag(name = "Auth", description = "Log in, refresh and log out")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Logs in.
     *
     * @param request the login details
     * @return 200 OK with the tokens and the role
     */
    @Operation(summary = "Log in", description = "Employees send the company code, admins leave it out.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Logged in", authService.login(request)));
    }

    /**
     * Gives new tokens when the access token has expired.
     *
     * @param request the refresh token
     * @return 200 OK with the new tokens and the role
     */
    @Operation(summary = "Get new tokens",
            description = "Each refresh token works once. Don't send the old access token with this call.")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login refreshed", authService.refresh(request)));
    }

    /**
     * Logs out. Also 200 for an unknown token, because then there is nothing left to end.
     *
     * @param request the refresh token
     * @return 200 OK
     */
    @Operation(summary = "Log out", description = "The access token still works until it expires.")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success("Logged out"));
    }
}
