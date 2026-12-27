package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.employee.dto.request.CreateDepartmentRequest;
import com.mindfire.leave.employee.dto.request.DepartmentRequest;
import com.mindfire.leave.employee.dto.response.DepartmentResponse;
import com.mindfire.leave.employee.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "Departments", description = "Departments of the company")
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
    @Operation(summary = "Create a department")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Department created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A field is not valid")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such company")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "The name is already used")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody CreateDepartmentRequest request) {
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
    @Operation(summary = "Get a department by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Department found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The id is not a positive number")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such department")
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
    @Operation(summary = "List all departments")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sorted by name, may be empty")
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
    @Operation(summary = "Rename a department")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Department renamed")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The name is not valid")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such department")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "The name is already used")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> renameDepartment(
            @PathVariable @Positive(message = ID_MESSAGE) Long id,
            @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Department renamed", departmentService.renameDepartment(id, request)));
    }

    /**
     * Deletes an empty department.
     *
     * @param id the department id
     * @return 204 No Content
     */
    @Operation(summary = "Delete a department")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Department deleted")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such department")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "It still has employees")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDepartment(@PathVariable @Positive(message = ID_MESSAGE) Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
