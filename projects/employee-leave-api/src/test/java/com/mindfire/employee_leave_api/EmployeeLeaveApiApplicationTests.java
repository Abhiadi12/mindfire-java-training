package com.mindfire.employee_leave_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Checks that the whole application context starts with the default (dev) profile.
 */
@SpringBootTest
class EmployeeLeaveApiApplicationTests {

    /** Fails if any bean, including the validated {@code AppProperties}, cannot be created. */
    @Test
    void contextLoads() {
    }
}
