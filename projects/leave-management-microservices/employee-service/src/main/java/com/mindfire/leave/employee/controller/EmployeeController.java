package com.mindfire.leave.employee.controller;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.common.dto.response.PageResponse;
import com.mindfire.leave.employee.dto.request.CreateEmployeeRequest;
import com.mindfire.leave.employee.dto.request.EmployeeFilter;
import com.mindfire.leave.employee.dto.request.UpdateEmployeeRequest;
import com.mindfire.leave.employee.dto.response.EmployeeResponse;
import com.mindfire.leave.employee.enums.EmployeeStatus;
import com.mindfire.leave.employee.enums.Role;
import com.mindfire.leave.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** REST endpoints for employees. Only handles HTTP; the rules are in the service. */
@Tag(name = "Employees", description = "People of the company")
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private static final String ID_MESSAGE = "Id must be a positive number";

    private final EmployeeService employeeService;

    /**
     * Creates an employee.
     *
     * @param request the employee details
     * @return 201 Created, with a {@code Location} header pointing to the new employee
     */
    @Operation(summary = "Create an employee",
            description = "Code, email and phone must be unique in the company.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Employee created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A field is not valid")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such department or manager")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Code, email or phone is already used")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "This person can't be a manager")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        EmployeeResponse employee = employeeService.createEmployee(request);
        return ResponseEntity.created(URI.create("/api/v1/employees/" + employee.id()))
                .body(ApiResponse.success("Employee created", employee));
    }

    /**
     * Returns one employee. Employees see themselves, managers also their team, admins everyone.
     *
     * @param id the employee id
     * @return 200 OK with the employee
     */
    @Operation(summary = "Get an employee by id")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employee found")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The id is not a positive number")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such employee (admin only)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @accessChecker.canView(#id, authentication.name)")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployee(
            @PathVariable @Positive(message = ID_MESSAGE) Long id) {
        return ResponseEntity.ok(ApiResponse.success("Employee found", employeeService.getEmployee(id)));
    }

    /**
     * Returns one page of employees. All filters are optional and work together. A manager gets
     * only their own team.
     *
     * @param departmentId only this department
     * @param role         only this role
     * @param status       only this status
     * @param name         a part of the full name
     * @param pageable     the page number, size and order
     * @param token        the caller's token
     * @return 200 OK with the page, which may be empty
     */
    @Operation(summary = "List employees",
            description = "Sort by employeeCode, firstName, lastName, joinedOn, role or status, "
                    + "for example joinedOn,desc. At most 100 per page.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "One page, may be empty")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Unknown sort field or filter value")
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<EmployeeResponse>>> getEmployees(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) EmployeeStatus status,
            @RequestParam(required = false) String name,
            @ParameterObject @PageableDefault(size = 20, sort = "lastName") Pageable pageable,
            @AuthenticationPrincipal Jwt token) {
        boolean isManager = "MANAGER".equals(token.getClaimAsString("role"));
        Long managerId = isManager ? Long.valueOf(token.getSubject()) : null;
        EmployeeFilter filter = new EmployeeFilter(departmentId, role, status, name, managerId);
        PageResponse<EmployeeResponse> page = employeeService.getEmployees(filter, pageable);
        return ResponseEntity.ok(ApiResponse.success("%d employee(s) found".formatted(page.totalElements()), page));
    }

    /**
     * Changes an employee.
     *
     * @param id      the employee id
     * @param request the new details
     * @return 200 OK with the changed employee
     */
    @Operation(summary = "Change an employee", description = "Send every field, also those that stay the same.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employee updated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A field is not valid")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such employee, department or manager")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email or phone is already used, or someone else changed this employee")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "A manager rule is broken")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable @Positive(message = ID_MESSAGE) Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Employee updated", employeeService.updateEmployee(id, request)));
    }

    /**
     * Marks an employee as having left.
     *
     * @param id the employee id
     * @return 204 No Content
     */
    @Operation(summary = "Deactivate an employee", description = "The status becomes INACTIVE. Nothing is deleted.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Employee deactivated")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No such employee")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "The person still has a team")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable @Positive(message = ID_MESSAGE) Long id) {
        employeeService.deactivateEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
