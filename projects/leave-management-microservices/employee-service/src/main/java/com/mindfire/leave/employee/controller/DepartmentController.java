package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.employee.dto.request.DepartmentRequest;
import com.mindfire.leave.employee.dto.response.DepartmentResponse;
import com.mindfire.leave.employee.service.DepartmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for departments. Only handles HTTP: checks the input, calls the service and wraps
 * the result. Errors are thrown and handled by the global handler.
 */
@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private static final String ID_MESSAGE = "Id must be a positive number";
    private final DepartmentService departmentService;

    /**
     * Creates a department.
     *
     * <p>
     * The {@code Location} header has only the path, without host and port, so it is also right for
     * a client that came through the gateway.
     *
     * @param request the department details
     * @return 201 Created, with a {@code Location} header pointing to the new department
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        DepartmentResponse department = departmentService.createDepartment(request);
        return ResponseEntity.created(URI.create("/api/v1/departments/" + department.id()))
                .body(ApiResponse.success("Department created", department));
    }

    /**
     * Returns one department.
     *
     * @param id the department id
     * @return 200 OK with the department
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartment(
            @PathVariable @Positive(message = ID_MESSAGE) Long id) {
        return ResponseEntity.ok(ApiResponse.success("Department found", departmentService.getDepartment(id)));
    }

    /**
     * Returns all departments of the company, sorted by name.
     *
     * @return 200 OK with the list, which may be empty
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {
        List<DepartmentResponse> departments = departmentService.getAllDepartments();
        return ResponseEntity.ok(
                ApiResponse.success("%d department(s) found".formatted(departments.size()), departments));
    }

    /**
     * Gives a department a new name.
     *
     * @param id      the department id
     * @param request the new details
     * @return 200 OK with the changed department
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> renameDepartment(
            @PathVariable @Positive(message = ID_MESSAGE) Long id,
            @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Department renamed", departmentService.renameDepartment(id, request)));
    }
}
