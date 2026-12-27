package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads and saves departments. Spring Data writes the implementation when the app starts. Every
 * method only sees the departments of the current company.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Checks if a name is taken in a company.
     *
     * @param tenantId the company
     * @param name     the department name
     * @return {@code true} if a department has this name
     */
    boolean existsByTenantIdAndName(Long tenantId, String name);

    /**
     * Checks if a name is taken by a different department of a company.
     *
     * @param tenantId the company
     * @param name     the department name
     * @param id       the department to leave out of the check
     * @return {@code true} if another department has this name
     */
    boolean existsByTenantIdAndNameAndIdNot(Long tenantId, String name, Long id);
}
