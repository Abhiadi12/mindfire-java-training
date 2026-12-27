package com.mindfire.leave.leaves.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.leaves.dto.request.ApplyLeaveRequest;
import com.mindfire.leave.leaves.dto.response.LeaveBalanceResponse;
import com.mindfire.leave.leaves.dto.response.LeaveRequestResponse;
import com.mindfire.leave.leaves.service.LeaveBalanceService;
import com.mindfire.leave.leaves.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST endpoints for leave. Only handles HTTP; the rules are in the services. */
@RestController
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveBalanceService leaveBalanceService;
    private final LeaveRequestService leaveRequestService;

    /**
     * Returns the caller's own balances for the current year. Admins have no leave.
     *
     * @param token the caller's token
     * @return 200 OK with one balance for every leave type
     */
    @GetMapping("/balance")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getMyBalances(@AuthenticationPrincipal Jwt token) {
        Long employeeId = Long.valueOf(token.getSubject());
        return ResponseEntity.ok(ApiResponse.success("Your leave balance", leaveBalanceService.getBalances(employeeId)));
    }

    /**
     * Applies for leave for the caller.
     *
     * @param token   the caller's token
     * @param request the leave they want
     * @return 201 Created with the saved request
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> apply(@AuthenticationPrincipal Jwt token,
                                                                   @Valid @RequestBody ApplyLeaveRequest request) {
        Long employeeId = Long.valueOf(token.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave request sent", leaveRequestService.apply(employeeId, request)));
    }
}
