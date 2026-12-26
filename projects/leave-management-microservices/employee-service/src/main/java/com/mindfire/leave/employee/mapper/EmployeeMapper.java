package com.mindfire.leave.employee.mapper;

import com.mindfire.leave.employee.dto.request.CreateEmployeeRequest;
import com.mindfire.leave.employee.dto.response.EmployeeResponse;
import com.mindfire.leave.employee.entity.Department;
import com.mindfire.leave.employee.entity.Employee;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Converts between the {@link Employee} entity and its DTOs. */
@Component
public class EmployeeMapper {

    /**
     * Makes a new, not yet saved, active employee.
     *
     * @param request      the validated request
     * @param passwordHash the BCrypt hash of the first password
     * @param department   the department the person works in
     * @param manager      the person's manager, or {@code null}
     * @return the new entity
     */
    public Employee toEntity(CreateEmployeeRequest request, String passwordHash, Department department, Employee manager) {
        return Employee.builder()
                .employeeCode(request.employeeCode())
                .firstName(request.firstName().strip())
                .lastName(request.lastName().strip())
                .email(request.email().toLowerCase(Locale.ROOT))
                .phone(request.phone())
                .passwordHash(passwordHash)
                .role(request.role())
                .status(EmployeeStatus.ACTIVE)
                .joinedOn(request.joinedOn())
                .department(department)
                .manager(manager)
                .build();
    }

    /**
     * Copies what the client may see. Call it inside a transaction, because it reads the lazy
     * department and manager.
     *
     * @param employee the entity
     * @return the response
     */
    public EmployeeResponse toResponse(Employee employee) {
        Department department = employee.getDepartment();
        Employee manager = employee.getManager();
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getRole(),
                employee.getStatus(),
                employee.getJoinedOn(),
                department.getId(),
                department.getName(),
                manager == null ? null : manager.getId(),
                manager == null ? null : manager.getFullName());
    }
}
