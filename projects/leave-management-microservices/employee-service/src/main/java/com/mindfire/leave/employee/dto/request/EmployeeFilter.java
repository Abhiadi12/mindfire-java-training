package com.mindfire.leave.employee.dto.request;

import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.enums.Role;

/**
 * Conditions for the employee list. {@code null} means "don't filter by this".
 *
 * @param departmentId only this department
 * @param role         only this role
 * @param status       only this status
 * @param name         a part of the full name
 * @param managerId    only people who report to this manager
 */
public record EmployeeFilter(Long departmentId, Role role, EmployeeStatus status, String name, Long managerId) {
}
