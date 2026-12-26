package com.mindfire.leave.employee.dto.response;

import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.enums.Role;

import java.time.LocalDate;

/**
 * An employee as the client sees it.
 *
 * @param id             the employee id
 * @param employeeCode   the company's own code for the person
 * @param firstName      the first name
 * @param lastName       the last name
 * @param email          the email address
 * @param phone          the phone number
 * @param role           what the person may do
 * @param status         whether the person still works here
 * @param joinedOn       the joining date
 * @param departmentId   the department id
 * @param departmentName the department name
 * @param managerId      the manager's id, or {@code null} for none
 * @param managerName    the manager's full name, or {@code null} for none
 */
public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        EmployeeStatus status,
        LocalDate joinedOn,
        Long departmentId,
        String departmentName,
        Long managerId,
        String managerName) {
}
