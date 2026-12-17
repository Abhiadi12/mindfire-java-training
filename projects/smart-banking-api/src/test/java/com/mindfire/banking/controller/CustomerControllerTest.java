package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.CreateCustomerRequest;
import com.mindfire.banking.dto.response.CustomerResponse;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ForbiddenException;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.CustomerService;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.WebTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.mindfire.banking.support.TestJwts.asAdmin;
import static com.mindfire.banking.support.TestJwts.asCustomer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link CustomerController}. Only MVC, Jackson, validation, the
 * exception handler and our security rules start; the service is a mock. This class also
 * covers most of {@link com.mindfire.banking.exception.GlobalExceptionHandler}.
 */
@WebMvcTest(CustomerController.class)
@Import(WebTestConfig.class)
class CustomerControllerTest {

    private static final String VALID_BODY = """
            {"fullName":"Asha Rao","email":"asha@example.com","phone":"9876543210","password":"Asha@2026"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private AccessChecker accessChecker;

    /**
     * The admin creates a customer: 201, a Location header and the envelope.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminCreatesCustomer() throws Exception {
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenReturn(CustomerResponse.from(TestData.customer(1L)));

        mockMvc.perform(post("/api/v1/customers").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/customers/1"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Customer created"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.errorCode").doesNotExist());
    }

    /**
     * No token: 401 from our security error handler.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void createWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));

        verifyNoInteractions(customerService);
    }

    /**
     * A customer may not create customers: 403 before the controller runs.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerCannotCreateCustomer() throws Exception {
        mockMvc.perform(post("/api/v1/customers").with(asCustomer(1L))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        verifyNoInteractions(customerService);
    }

    /**
     * Bad fields: 400 with every failed field listed, and the service is never called.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void invalidBodyListsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/customers").with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Asha Rao","email":"bad","phone":"123","password":"Asha@2026"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[?(@.field == 'email')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'phone')]").exists());

        verifyNoInteractions(customerService);
    }

    /**
     * Broken JSON: 400 MALFORMED_REQUEST.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void brokenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/api/v1/customers").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_REQUEST"));
    }

    /**
     * Not JSON at all: 415.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void plainTextIsUnsupported() throws Exception {
        mockMvc.perform(post("/api/v1/customers").with(asAdmin()).contentType(MediaType.TEXT_PLAIN).content("hi"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.errorCode").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    /**
     * Our duplicate exception becomes 409.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void duplicateEmailIsConflict() throws Exception {
        when(customerService.createCustomer(any())).thenThrow(new DuplicateResourceException("Customer", "email"));

        mockMvc.perform(post("/api/v1/customers").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Customer with this email already exists"))
                .andExpect(jsonPath("$.path").value("/api/v1/customers"));
    }

    /**
     * Two requests racing past the exists-check hit the unique key: still 409.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void uniqueKeyRaceIsConflict() throws Exception {
        when(customerService.createCustomer(any())).thenThrow(new DuplicateKeyException("uk_customer_email"));

        mockMvc.perform(post("/api/v1/customers").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));
    }

    /**
     * Any unexpected error is a 500 with a safe message, never the real cause.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unexpectedErrorIsSafe500() throws Exception {
        when(customerService.getAllCustomers()).thenThrow(new IllegalStateException("secret internal detail"));

        mockMvc.perform(get("/api/v1/customers").with(asAdmin()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again later."));
    }

    /**
     * A customer sees their own record; the controller passes the caller's token to the checker.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerGetsOwnRecord() throws Exception {
        when(customerService.getCustomer(1L)).thenReturn(CustomerResponse.from(TestData.customer(1L)));

        mockMvc.perform(get("/api/v1/customers/1").with(asCustomer(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("asha@example.com"));

        verify(accessChecker).checkCustomer(eq(1L), any(Jwt.class));
    }

    /**
     * When the checker says no, the answer is 403 and the service is not called.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerCannotGetOtherRecord() throws Exception {
        doThrow(new ForbiddenException("You can only see your own customer details"))
                .when(accessChecker).checkCustomer(eq(2L), any(Jwt.class));

        mockMvc.perform(get("/api/v1/customers/2").with(asCustomer(1L)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.errorCode").value("ACCESS_DENIED"));

        verifyNoInteractions(customerService);
    }

    /**
     * A zero id fails @Positive on the path variable: 400 naming the id.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void zeroIdFailsValidation() throws Exception {
        mockMvc.perform(get("/api/v1/customers/0").with(asAdmin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    /**
     * A non-number id cannot become a Long: 400.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void textIdIsMalformed() throws Exception {
        mockMvc.perform(get("/api/v1/customers/abc").with(asAdmin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));
    }

    /**
     * The admin lists customers, and the message counts them.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminListsCustomers() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(CustomerResponse.from(TestData.customer(1L))));

        mockMvc.perform(get("/api/v1/customers").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("1 customer(s) found"))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    /**
     * DELETE has no handler: 405.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void deleteIsNotAllowed() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/1").with(asAdmin()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.errorCode").value("METHOD_NOT_ALLOWED"));
    }

    /**
     * A URL with no endpoint: 404 ENDPOINT_NOT_FOUND.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unknownUrlIsEndpointNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/nothing-here").with(asAdmin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("ENDPOINT_NOT_FOUND"));
    }
}
