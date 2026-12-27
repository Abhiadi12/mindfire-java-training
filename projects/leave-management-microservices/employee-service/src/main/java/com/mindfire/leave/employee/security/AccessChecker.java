package com.mindfire.leave.employee.security;

import com.mindfire.leave.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Answers questions that a role alone can't, for example "is this your team member?". */
@Component
@RequiredArgsConstructor
public class AccessChecker {

    private final EmployeeRepository employeeRepository;

    /**
     * Checks if the caller may see this employee: themselves, or someone who reports to them.
     *
     * @param employeeId the employee to open
     * @param callerId   the id from the token
     * @return {@code true} if they may
     */
    public boolean canView(Long employeeId, String callerId) {
        Long me = Long.valueOf(callerId);
        return employeeId.equals(me) || employeeRepository.existsByIdAndManagerId(employeeId, me);
    }
}
