package com.mindfire.leave.leaves.service;

import com.mindfire.leave.leaves.dto.response.LeaveBalanceResponse;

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
}
