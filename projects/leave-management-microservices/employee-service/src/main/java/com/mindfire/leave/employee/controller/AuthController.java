package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.employee.dto.request.LoginRequest;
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

/** REST endpoints for logging in. Only handles HTTP; the rules are in the service. */
@Tag(name = "Auth", description = "Log in")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Logs in.
     *
     * @param request the login details
     * @return 200 OK with who logged in
     */
    @Operation(summary = "Log in", description = "Employees send the company code, admins leave it out.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Logged in", authService.login(request)));
    }
}
