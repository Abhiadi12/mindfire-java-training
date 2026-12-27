package com.mindfire.leave.employee.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body for creating a department.
 *
 * @param companyCode the company that gets the department
 * @param name        the department name
 */
public record CreateDepartmentRequest(

        @Schema(example = "MINDFIRE")
        @NotBlank(message = "Company code is required")
        String companyCode,

        @Schema(example = "Legal")
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name) {
}
