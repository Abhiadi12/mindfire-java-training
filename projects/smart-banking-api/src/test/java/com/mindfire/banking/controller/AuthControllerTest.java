package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.LoginRequest;
import com.mindfire.banking.dto.response.LoginResponse;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.exception.InvalidCredentialsException;
import com.mindfire.banking.service.AuthService;
import com.mindfire.banking.support.WebTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.mindfire.banking.support.TestJwts.asCustomer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link AuthController}.
 */
@WebMvcTest(AuthController.class)
@Import(WebTestConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    /**
     * Login needs no token and returns the access token.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void loginIsPublic() throws Exception {
        when(authService.login(new LoginRequest("asha@example.com", "Asha@2026")))
                .thenReturn(new LoginResponse("signed-token", "Bearer", 1800, Role.CUSTOMER));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"asha@example.com\",\"password\":\"Asha@2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("signed-token"))
                .andExpect(jsonPath("$.data.role").value("CUSTOMER"));
    }

    /**
     * Wrong credentials are 401 with the general message.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void wrongCredentialsAreUnauthorized() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"asha@example.com\",\"password\":\"nope-nope1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    /**
     * A missing password is 400 and the service is not called.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void missingPasswordFailsValidation() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"asha@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));

        verifyNoInteractions(authService);
    }

    /**
     * Logout passes the caller's decoded token to the service.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void logoutUsesTheCallersToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout").with(asCustomer(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out"));

        verify(authService).logout(any(Jwt.class));
    }

    /**
     * A bearer token the decoder rejects is 401, the same as no token.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void badBearerTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/customers").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"));
    }
}
