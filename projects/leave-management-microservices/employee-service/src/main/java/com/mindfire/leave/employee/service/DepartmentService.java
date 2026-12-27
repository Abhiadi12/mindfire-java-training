package com.mindfire.leave.employee.service;

import com.mindfire.leave.employee.dto.request.CreateDepartmentRequest;
import com.mindfire.leave.employee.dto.request.DepartmentRequest;
import com.mindfire.leave.employee.dto.response.DepartmentResponse;

import java.util.List;

/** What can be done with the departments of the current company. */
public interface DepartmentService {

    /**
     * Creates a department.
     *
     * @param request the validated request
     * @return the created department
     */
    DepartmentResponse createDepartment(CreateDepartmentRequest request);

    /**
     * Returns one department.
     *
     * @param id the department id
     * @return the department
     */
    DepartmentResponse getDepartment(Long id);

    /**
     * Returns all departments, sorted by name.
     *
     * @return the departments, or an empty list
     */
    List<DepartmentResponse> getAllDepartments();

    /**
     * Gives a department a new name.
     *
     * @param id      the department id
     * @param request the validated request
     * @return the changed department
     */
    DepartmentResponse renameDepartment(Long id, DepartmentRequest request);

    /**
     * Deletes an empty department.
     *
     * @param id the department id
     */
    void deleteDepartment(Long id);
}
