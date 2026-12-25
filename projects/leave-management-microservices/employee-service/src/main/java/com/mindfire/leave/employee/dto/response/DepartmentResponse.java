package com.mindfire.leave.employee.dto.response;

/**
 * A department as the client sees it. The company id is left out: it is our own detail.
 *
 * @param id   the department id
 * @param name the department name
 */
public record DepartmentResponse(Long id, String name) {
}
