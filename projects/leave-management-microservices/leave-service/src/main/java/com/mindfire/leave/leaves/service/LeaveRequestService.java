package com.mindfire.leave.leaves.service;

import com.mindfire.leave.leaves.dto.request.ApplyLeaveRequest;
import com.mindfire.leave.leaves.dto.response.LeaveRequestResponse;

/** What can be done with leave requests. */
public interface LeaveRequestService {

    /**
     * Applies for leave. The request starts as PENDING.
     *
     * @param employeeId the employee who applies
     * @param request    the leave they want
     * @return the saved request
     */
    LeaveRequestResponse apply(Long employeeId, ApplyLeaveRequest request);
}
