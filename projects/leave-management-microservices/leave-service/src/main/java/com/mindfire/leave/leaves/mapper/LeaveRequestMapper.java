package com.mindfire.leave.leaves.mapper;

import com.mindfire.leave.leaves.client.EmployeeInfo;
import com.mindfire.leave.leaves.dto.request.ApplyLeaveRequest;
import com.mindfire.leave.leaves.dto.response.LeaveRequestResponse;
import com.mindfire.leave.leaves.entity.LeaveRequest;
import com.mindfire.leave.leaves.enums.LeaveStatus;
import org.springframework.stereotype.Component;

/** Converts between the {@link LeaveRequest} entity and its DTOs. */
@Component
public class LeaveRequestMapper {

    /**
     * Makes a new, not yet saved request that waits for a decision.
     *
     * @param request  the validated request
     * @param employee who applies, from employee-service
     * @param days     how many days
     * @return the new entity
     */
    public LeaveRequest toEntity(ApplyLeaveRequest request, EmployeeInfo employee, int days) {
        return LeaveRequest.builder()
                .employeeId(employee.id())
                .employeeName(employee.firstName() + " " + employee.lastName())
                .managerId(employee.managerId())
                .leaveType(request.leaveType())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .days(days)
                .reason(request.reason().strip())
                .status(LeaveStatus.PENDING)
                .build();
    }

    /**
     * Copies what the client may see.
     *
     * @param leave the entity
     * @return the response
     */
    public LeaveRequestResponse toResponse(LeaveRequest leave) {
        return new LeaveRequestResponse(leave.getId(), leave.getEmployeeId(), leave.getEmployeeName(),
                leave.getManagerId(), leave.getLeaveType(), leave.getStartDate(), leave.getEndDate(),
                leave.getDays(), leave.getReason(), leave.getStatus());
    }
}
