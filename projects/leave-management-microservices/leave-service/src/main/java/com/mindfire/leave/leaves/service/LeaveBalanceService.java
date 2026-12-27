package com.mindfire.leave.leaves.service;

import com.mindfire.leave.leaves.dto.response.LeaveBalanceResponse;
import com.mindfire.leave.leaves.enums.LeaveType;

import java.util.List;

/** What can be done with leave balances. */
public interface LeaveBalanceService {

    /**
     * Returns the balances of the current year, one for every leave type.
     *
     * @param employeeId the employee id
     * @return the balances
     */
    List<LeaveBalanceResponse> getBalances(Long employeeId);

    /**
     * Returns the balance of one leave type in one year.
     *
     * @param employeeId the employee id
     * @param type       the leave type
     * @param year       the year
     * @return the balance
     */
    LeaveBalanceResponse getBalance(Long employeeId, LeaveType type, int year);
}
