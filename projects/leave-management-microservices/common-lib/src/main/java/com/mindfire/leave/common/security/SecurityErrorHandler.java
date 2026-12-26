package com.mindfire.leave.common.security;

import com.mindfire.leave.common.dto.response.ApiResponse;
import com.mindfire.leave.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * Handles authentication failures by returning an HTTP 401 Unauthorized response
 * in the application's standard {@link ApiResponse} format.
 *
 * <p>This handler is invoked by Spring Security when an unauthenticated request
 * attempts to access a protected resource. Since these failures occur within
 * the Spring Security filter chain, they are not handled by the global
 * {@code @RestControllerAdvice} exception handler.</p>
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;

    /**
     * Called when the caller is not logged in.
     *
     * @param request       the request
     * @param response      the response to write to
     * @param authException why the caller is unknown
     * @throws IOException if the response can't be written
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json");
        jsonMapper.writeValue(response.getOutputStream(),
                ApiResponse.failure(ErrorCode.UNAUTHORIZED, "Login required", request.getRequestURI(), null));
    }
}
