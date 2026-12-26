package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Employee;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/** Reads and saves employees of the current company. */
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    /**
     * Finds one employee, with the department and the manager in the same query.
     *
     * @param id the employee id
     * @return the employee, or empty
     */
    @Override
    @EntityGraph(attributePaths = {"department", "manager"})
    Optional<Employee> findById(Long id);

    /**
     * Finds one page of employees, with their departments and managers in the same query. Without
     * the graph, every row could cost extra queries (the N+1 problem).
     *
     * @param filter   the conditions
     * @param pageable the page number, size and order
     * @return the page
     */
    @Override
    @EntityGraph(attributePaths = {"department", "manager"})
    Page<Employee> findAll(Specification<Employee> filter, Pageable pageable);

    /**
     * Checks if an employee code is taken.
     *
     * @param employeeCode the code
     * @return {@code true} if it is taken
     */
    boolean existsByEmployeeCode(String employeeCode);

    /**
     * Checks if an email is taken.
     *
     * @param email the email, in lowercase
     * @return {@code true} if it is taken
     */
    boolean existsByEmail(String email);

    /**
     * Checks if a phone number is taken.
     *
     * @param phone the phone number
     * @return {@code true} if it is taken
     */
    boolean existsByPhone(String phone);

    /**
     * Checks if someone reports to this manager.
     *
     * @param managerId the manager's id
     * @param status    only count people with this status
     * @return {@code true} if at least one person does
     */
    boolean existsByManagerIdAndStatus(Long managerId, EmployeeStatus status);

    /**
     * Checks if a department has people in it, including those who have left.
     *
     * @param departmentId the department id
     * @return {@code true} if at least one person is in it
     */
    boolean existsByDepartmentId(Long departmentId);
}
