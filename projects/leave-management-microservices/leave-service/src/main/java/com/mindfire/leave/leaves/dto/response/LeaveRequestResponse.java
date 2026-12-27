package com.mindfire.leave.leaves.dto.response;

import com.mindfire.leave.leaves.enums.LeaveStatus;
import com.mindfire.leave.leaves.enums.LeaveType;

import java.time.LocalDate;

/**
 * A leave request as the client sees it.
 *
 * @param id           the request id
 * @param employeeId   who applied
 * @param employeeName their name
 * @param managerId    who should decide, or {@code null} for an admin
 * @param leaveType    the leave type
 * @param startDate    the first day
 * @param endDate      the last day
 * @param days         how many days
 * @param reason       why
 * @param status       where the request is right now
 */
public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long managerId,
        LeaveType leaveType,
        LocalDate startDate,
        LocalDate endDate,
        int days,
        String reason,
        LeaveStatus status) {
}
