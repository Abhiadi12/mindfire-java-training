package com.mindfire.leave.leaves.entity;

import com.mindfire.leave.common.entity.BaseEntity;
import com.mindfire.leave.leaves.enums.LeaveStatus;
import com.mindfire.leave.leaves.enums.LeaveType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** One request for leave. */
@Entity
@Table(name = "leave_request")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LeaveRequest extends BaseEntity {

    @Column(name = "employee_id", nullable = false, updatable = false)
    private Long employeeId;

    /** Copied when applying, so a list needs no call to employee-service. */
    @Column(name = "employee_name", nullable = false, updatable = false, length = 201)
    private String employeeName;

    /** The manager at the time of applying, or {@code null}. Then only an admin can decide. */
    @Column(name = "manager_id", updatable = false)
    private Long managerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, updatable = false, length = 20)
    private LeaveType leaveType;

    @Column(name = "start_date", nullable = false, updatable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false, updatable = false)
    private LocalDate endDate;

    @Column(name = "days", nullable = false, updatable = false)
    private int days;

    @Column(name = "reason", nullable = false, updatable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private LeaveStatus status;
}
