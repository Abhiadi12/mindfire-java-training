package com.mindfire.leave.leaves.repository;

import com.mindfire.leave.leaves.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and saves leave requests of the current company. */
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
}
