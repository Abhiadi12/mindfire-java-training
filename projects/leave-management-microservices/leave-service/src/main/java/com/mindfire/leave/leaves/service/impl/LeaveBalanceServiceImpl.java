package com.mindfire.leave.leaves.service.impl;

import com.mindfire.leave.leaves.dto.response.LeaveBalanceResponse;
import com.mindfire.leave.leaves.entity.LeaveBalance;
import com.mindfire.leave.leaves.enums.LeaveType;
import com.mindfire.leave.leaves.repository.LeaveBalanceRepository;
import com.mindfire.leave.leaves.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Default {@link LeaveBalanceService}. */
@Service
@RequiredArgsConstructor
public class LeaveBalanceServiceImpl implements LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;

    /**
     * Builds one balance for every leave type.
     *
     * @param employeeId the employee id
     * @return the balances
     */
    @Override
    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getBalances(Long employeeId) {
        int year = LocalDate.now().getYear();
        return Arrays.stream(LeaveType.values())
                .map(type -> getBalance(employeeId, type, year))
                .toList();
    }

    /**
     * Reads one balance. Without a row nothing was used yet, so all days are left.
     *
     * @param employeeId the employee id
     * @param type       the leave type
     * @param year       the year
     * @return the balance
     */
    @Override
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getBalance(Long employeeId, LeaveType type, int year) {
        int allocated = type.getDaysPerYear();
        int used = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndLeaveYear(employeeId, type, year)
                .map(LeaveBalance::getUsed)
                .orElse(0);
        return new LeaveBalanceResponse(type, allocated, used, allocated - used);
    }
}
