package com.mindfire.leave.leaves.repository;

import com.mindfire.leave.leaves.entity.LeaveBalance;
import com.mindfire.leave.leaves.enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Reads and saves leave balances of the current company. */
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    /**
     * Finds the balance of one leave type in one year.
     *
     * @param employeeId the employee id
     * @param leaveType  the leave type
     * @param leaveYear  the year, for example 2026
     * @return the balance, or empty if no days were used yet
     */
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndLeaveYear(Long employeeId, LeaveType leaveType,
                                                                    int leaveYear);
}
