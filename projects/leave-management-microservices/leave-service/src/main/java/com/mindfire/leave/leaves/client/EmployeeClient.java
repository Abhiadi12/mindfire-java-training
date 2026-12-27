package com.mindfire.leave.leaves.client;

import com.mindfire.leave.common.dto.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Calls employee-service. Feign writes the code; the address comes from Eureka. */
@FeignClient("employee-service")
public interface EmployeeClient {

    /**
     * Reads one employee.
     *
     * @param id the employee id
     * @return the reply of employee-service
     */
    @GetMapping("/api/v1/employees/{id}")
    ApiResponse<EmployeeInfo> getEmployee(@PathVariable("id") Long id);
}