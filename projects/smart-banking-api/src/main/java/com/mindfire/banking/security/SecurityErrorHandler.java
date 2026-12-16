package com.mindfire.banking.security;

import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * Writes 401 and 403 errors from Spring Security in our {@link ApiResponse} format.
 *
 * <p>
 * These errors happen in Spring Security's filters, before any controller runs, so the
 * {@code GlobalExceptionHandler} never sees them. Spring calls this class instead.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    /**
     * Called when the token is missing, invalid, expired or logged out.
     *
     * @param request       the request
     * @param response      the response to write the 401 to
     * @param authException why the caller could not be identified
     * @throws IOException if the response cannot be written
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        write(request, response, ErrorCode.UNAUTHORIZED,
                "Login required: the token is missing, invalid, expired or logged out");
    }

    /**
     * Called when the caller is logged in but their role may not use this endpoint.
     *
     * @param request               the request
     * @param response              the response to write the 403 to
     * @param accessDeniedException why access was refused
     * @throws IOException if the response cannot be written
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        write(request, response, ErrorCode.ACCESS_DENIED, "You are not allowed to do this");
    }

    /**
     * Logs the error and writes it as JSON.
     *
     * @param request  the request
     * @param response the response
     * @param code     the error code, which also gives the status
     * @param message  the message for the client
     * @throws IOException if the response cannot be written
     */
    private void write(HttpServletRequest request, HttpServletResponse response,
                       ErrorCode code, String message) throws IOException {
        log.warn("{} on {} {}", code, request.getMethod(), request.getRequestURI());
        response.setStatus(code.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(),
                ApiResponse.failure(code, message, request.getRequestURI(), null));
    }
}
