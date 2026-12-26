package com.mindfire.leave.employee.service;

import com.mindfire.leave.common.dto.response.PageResponse;
import com.mindfire.leave.employee.dto.request.CreateEmployeeRequest;
import com.mindfire.leave.employee.dto.request.EmployeeFilter;
import com.mindfire.leave.employee.dto.request.UpdateEmployeeRequest;
import com.mindfire.leave.employee.dto.response.EmployeeResponse;
import org.springframework.data.domain.Pageable;

/** What can be done with the employees of the current company. */
public interface EmployeeService {

    /**
     * Creates an active employee.
     *
     * @param request the validated request
     * @return the created employee
     */
    EmployeeResponse createEmployee(CreateEmployeeRequest request);

    /**
     * Returns one employee.
     *
     * @param id the employee id
     * @return the employee
     */
    EmployeeResponse getEmployee(Long id);

    /**
     * Returns one page of employees.
     *
     * @param filter   the conditions
     * @param pageable the page number, size and order
     * @return the page, which may be empty
     */
    PageResponse<EmployeeResponse> getEmployees(EmployeeFilter filter, Pageable pageable);

    /**
     * Changes an employee.
     *
     * @param id      the employee id
     * @param request the validated request
     * @return the changed employee
     */
    EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request);

    /**
     * Marks an employee as having left. The row stays, because the leave history needs it.
     *
     * @param id the employee id
     */
    void deactivateEmployee(Long id);
}
