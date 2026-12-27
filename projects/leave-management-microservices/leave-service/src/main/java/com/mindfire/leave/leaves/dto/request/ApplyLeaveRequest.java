package com.mindfire.leave.leaves.dto.request;

import com.mindfire.leave.leaves.enums.LeaveType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Body for applying for leave. There is no employee id, it comes from the token.
 *
 * @param leaveType the leave type
 * @param startDate the first day
 * @param endDate   the last day, the same as the first for one day
 * @param reason    why
 */
public record ApplyLeaveRequest(
        @NotNull(message = "Leave type is required")
        LeaveType leaveType,

        @NotNull(message = "Start date is required")
        @FutureOrPresent(message = "Start date can't be in the past")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotBlank(message = "Reason is required")
        @Size(max = 255, message = "Reason must be at most 255 characters")
        String reason) {
}
