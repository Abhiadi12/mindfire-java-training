package com.mindfire.leave.leaves.service.impl;

import com.mindfire.leave.common.exception.BusinessRuleException;
import com.mindfire.leave.leaves.client.EmployeeClient;
import com.mindfire.leave.leaves.client.EmployeeInfo;
import com.mindfire.leave.leaves.dto.request.ApplyLeaveRequest;
import com.mindfire.leave.leaves.dto.response.LeaveRequestResponse;
import com.mindfire.leave.leaves.entity.LeaveRequest;
import com.mindfire.leave.leaves.mapper.LeaveRequestMapper;
import com.mindfire.leave.leaves.repository.LeaveRequestRepository;
import com.mindfire.leave.leaves.service.LeaveBalanceService;
import com.mindfire.leave.leaves.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Default {@link LeaveRequestService}. */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final LeaveRequestMapper leaveRequestMapper;
    private final EmployeeClient employeeClient;

    /**
     * Checks the dates and the balance, asks employee-service who the manager is, then saves.
     *
     * @param employeeId the employee who applies
     * @param request    the leave they want
     * @return the saved request
     */
    @Override
    @Transactional
    public LeaveRequestResponse apply(Long employeeId, ApplyLeaveRequest request) {
        int days = countDays(request.startDate(), request.endDate());
        int remaining = leaveBalanceService
                .getBalance(employeeId, request.leaveType(), request.startDate().getYear())
                .remaining();
        if (days > remaining) {
            throw new BusinessRuleException("You asked for %d days but only %d are left".formatted(days, remaining));
        }

        EmployeeInfo employee = employeeClient.getEmployee(employeeId).data();

        LeaveRequest saved = leaveRequestRepository.save(leaveRequestMapper.toEntity(request, employee, days));
        log.info("Leave request {} created by employee {}", saved.getId(), employeeId);
        return leaveRequestMapper.toResponse(saved);
    }

    /**
     * Counts the days, with the first and the last day included.
     *
     * @param start the first day
     * @param end   the last day
     * @return the number of days
     */
    private int countDays(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new BusinessRuleException("End date can't be before start date");
        }
        if (start.getYear() != end.getYear()) {
            throw new BusinessRuleException("Both dates must be in the same year");
        }
        return (int) ChronoUnit.DAYS.between(start, end) + 1;
    }
}
