package com.mindfire.leave.leaves.client;

/**
 * The few employee fields this service needs. The other fields in the reply are ignored.
 *
 * @param id        the employee id
 * @param firstName the first name
 * @param lastName  the last name
 * @param managerId the manager's id, or {@code null} for none
 */
public record EmployeeInfo(Long id, String firstName, String lastName, Long managerId) {
}