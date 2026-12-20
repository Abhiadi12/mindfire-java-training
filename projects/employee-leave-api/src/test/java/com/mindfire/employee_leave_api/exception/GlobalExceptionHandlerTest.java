package com.mindfire.employee_leave_api.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link GlobalExceptionHandler}.
 *
 * <p>
 * {@code @WebMvcTest} picks up {@code @RestControllerAdvice} classes automatically. A test-only
 * controller throws each kind of error, so we can check the status and the JSON envelope.
 */
@WebMvcTest(GlobalExceptionHandlerTest.FailingController.class)
@Import(GlobalExceptionHandlerTest.FailingController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * A URL with no endpoint gives our JSON 404, not Spring's default error page.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unknownUrlGivesJson404() throws Exception {
        mockMvc.perform(get("/no-such-url"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("ENDPOINT_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/no-such-url"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /**
     * Our own exception: the status and the error code come from its {@link ErrorCode}.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void appExceptionUsesItsErrorCode() throws Exception {
        mockMvc.perform(get("/test/employees/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Employee not found with id: 5"));
    }

    /**
     * A body that fails {@code @Valid} lists each bad field.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void invalidBodyListsFieldErrors() throws Exception {
        mockMvc.perform(post("/test/departments").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("name is required"));
    }

    /**
     * Broken JSON gives 400, not 500.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void brokenJsonGives400() throws Exception {
        mockMvc.perform(post("/test/departments").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_REQUEST"));
    }

    /**
     * A wrong HTTP method gives 405.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void wrongMethodGives405() throws Exception {
        mockMvc.perform(delete("/test/departments"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.errorCode").value("METHOD_NOT_ALLOWED"));
    }

    /**
     * An unexpected error gives 500 with a generic message; the real cause is never sent back.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unexpectedErrorHidesDetails() throws Exception {
        mockMvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again later."))
                .andExpect(content().string(not(containsString("secret table"))));
    }

    /**
     * A small request body for the validation tests.
     *
     * @param name the department name; must not be blank
     */
    record TestDepartmentRequest(@NotBlank(message = "name is required") String name) {
    }

    /**
     * A test-only controller that fails in different ways.
     */
    @RestController
    static class FailingController {

        /**
         * Always throws "not found".
         *
         * @param id the employee id
         * @return never returns
         */
        @GetMapping("/test/employees/{id}")
        String employee(@PathVariable long id) {
            throw new ResourceNotFoundException("Employee", "id", id);
        }

        /**
         * Accepts a body so {@code @Valid} and JSON parsing can fail.
         *
         * @param request the body
         * @return the name
         */
        @PostMapping("/test/departments")
        String create(@Valid @RequestBody TestDepartmentRequest request) {
            return request.name();
        }

        /**
         * Fails with an unexpected error whose message must not reach the client.
         *
         * @return never returns
         */
        @GetMapping("/test/boom")
        String boom() {
            throw new IllegalStateException("secret table leave_request is broken");
        }
    }
}
