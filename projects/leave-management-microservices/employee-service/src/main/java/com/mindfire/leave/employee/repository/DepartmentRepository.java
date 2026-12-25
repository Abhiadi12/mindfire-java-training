package com.mindfire.leave.employee.repository;

import com.mindfire.leave.employee.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads and saves departments. Spring Data writes the implementation when the app starts. Every
 * method only sees the departments of the current company.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Checks if a name is taken.
     *
     * @param name the department name
     * @return {@code true} if a department has this name
     */
    boolean existsByName(String name);

    /**
     * Checks if a name is taken by a different department.
     *
     * @param name the department name
     * @param id   the department to leave out of the check
     * @return {@code true} if another department has this name
     */
    boolean existsByNameAndIdNot(String name, Long id);
}
