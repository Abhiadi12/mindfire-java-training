package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.employee.dto.request.CreateAdminRequest;
import com.mindfire.leave.employee.dto.response.AdminResponse;
import com.mindfire.leave.employee.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for admins. Only handles HTTP; the rules are in the service. */
@Tag(name = "Admins", description = "Super users of the app, not part of any company")
@RestController
@RequestMapping("/api/v1/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    /**
     * Creates another admin.
     *
     * @param request the name and email
     * @return 201 Created with the new admin
     */
    @Operation(summary = "Create an admin", description = "The new admin gets the default admin password.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Admin created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A field is not valid")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Another admin already uses this email")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminResponse>> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin created", adminService.createAdmin(request)));
    }
}
