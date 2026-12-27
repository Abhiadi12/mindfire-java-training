package com.mindfire.leave.leaves.entity;

import com.mindfire.leave.common.entity.BaseEntity;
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

/** How many days of one leave type an employee has in one year. */
@Entity
@Table(name = "leave_balance")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LeaveBalance extends BaseEntity {

    /** Only the id, because the employee is in the database of employee-service. */
    @Column(name = "employee_id", nullable = false, updatable = false)
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, updatable = false, length = 20)
    private LeaveType leaveType;

    @Column(name = "leave_year", nullable = false, updatable = false)
    private int leaveYear;

    /** The days for the whole year. */
    @Column(name = "allocated", nullable = false)
    private int allocated;

    /** The days already taken. */
    @Column(name = "used", nullable = false)
    private int used;
}
