package com.mindfire.leave.employee.mapper;

import com.mindfire.leave.employee.dto.request.CreateDepartmentRequest;
import com.mindfire.leave.employee.dto.response.DepartmentResponse;
import com.mindfire.leave.employee.entity.Department;
import org.springframework.stereotype.Component;

/** Converts between the {@link Department} entity and its DTOs. */
@Component
public class DepartmentMapper {

    /**
     * Makes a new, not yet saved department. Spaces around the name are removed.
     *
     * @param request the validated request
     * @return the new entity
     */
    public Department toEntity(CreateDepartmentRequest request) {
        return Department.builder().name(request.name().strip()).build();
    }

    /**
     * Copies what the client may see.
     *
     * @param department the entity
     * @return the response
     */
    public DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(department.getId(), department.getName());
    }
}
