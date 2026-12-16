package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.CreateCustomerRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.CustomerResponse;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for customers under {@code /api/v1/customers}.
 *
 * <p>
 * The controller only handles HTTP: it validates input, calls the service, and wraps the
 * result in an {@link ApiResponse}. Errors are thrown and handled by the global handler.
 *
 * <p>
 * Swagger's own annotation is also called {@code ApiResponse}, so it is written with its full
 * package name here to keep it apart from our response envelope.
 */
@Tag(name = "Customers", description = "Create and look up bank customers")
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final AccessChecker accessChecker;

    /**
     * Creates a customer.
     *
     * @param request the customer details
     * @return 201 Created, with a {@code Location} header pointing to the new customer
     */
    @Operation(summary = "Create a customer",
            description = "Email and phone must be unique. The email is stored in lowercase. "
                    + "Also creates the customer's login: the email is the username, "
                    + "and the password is stored only as a BCrypt hash.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Customer created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "A field is missing or not valid",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "The email or phone is already used",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse customer = customerService.createCustomer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(customer.id())
                .toUri();
        return ResponseEntity.created(location).body(ApiResponse.success("Customer created", customer));
    }

    /**
     * Returns one customer.
     *
     * @param id the customer id, must be positive
     * @param jwt the caller's token, filled in by Spring Security
     * @return 200 OK with the customer
     */
    @Operation(summary = "Get a customer by id")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Customer found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "The id is not a positive number",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No customer with this id",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(
            @Parameter(description = "Customer id", example = "1")
            @PathVariable @Positive(message = "Id must be a positive number") Long id,
            @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkCustomer(id, jwt);
        return ResponseEntity.ok(ApiResponse.success("Customer found", customerService.getCustomer(id)));
    }

    /**
     * Returns all customers, newest first.
     *
     * @return 200 OK with the list, which may be empty
     */
    @Operation(summary = "List all customers", description = "Newest first. The list may be empty.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(ApiResponse.success("%d customer(s) found".formatted(customers.size()), customers));
    }
}
