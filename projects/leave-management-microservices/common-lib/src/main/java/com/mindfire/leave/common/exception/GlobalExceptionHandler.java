package com.mindfire.leave.common.exception;

import com.mindfire.leave.common.dto.response.ApiFieldError;
import com.mindfire.leave.common.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.stream.Stream;

/**
 * Turns every exception thrown by a controller into an {@link ApiResponse} with the right
 * HTTP status.
 *
 * <p>
 * Controllers and services only throw; they never build error responses themselves.
 * Client mistakes (4xx) are logged as WARN without a stack trace. Server failures (5xx) are
 * logged as ERROR with the full stack trace, and the client gets a generic message only.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles all of this application's own exceptions. The status comes from the error code.
     *
     * @param ex      the exception
     * @param request the current request
     * @return the failure response
     */
    @ExceptionHandler(LeaveAppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(LeaveAppException ex,
                                                                HttpServletRequest request) {
        return clientError(ex.getErrorCode(), ex.getMessage(), request, null);
    }

    /**
     * Handles {@code @Valid} failures on a request body and lists every bad field.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 400 response with the field errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex,
                                                              HttpServletRequest request) {
        List<ApiFieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiFieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        return clientError(ErrorCode.VALIDATION_FAILED, "Validation failed", request, errors);
    }

    /**
     * Handles validation failures on URL values, for example {@code @Positive} on an id.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 400 response with the parameter errors
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleParameterValidation(HandlerMethodValidationException ex,
                                                                       HttpServletRequest request) {
        List<ApiFieldError> errors = ex.getParameterValidationResults().stream()
                .flatMap(GlobalExceptionHandler::toFieldErrors)
                .toList();
        return clientError(ErrorCode.VALIDATION_FAILED, "Validation failed", request, errors);
    }

    /**
     * Turns one failed parameter into field errors. A request body ({@link ParameterErrors})
     * reports each bad field by its own name, for example {@code amount}. A simple value such
     * as a path variable reports the parameter name, for example {@code id}.
     *
     * @param result the validation result of one parameter
     * @return the field errors
     */
    private static Stream<ApiFieldError> toFieldErrors(ParameterValidationResult result) {
        if (result instanceof ParameterErrors parameterErrors) {
            return parameterErrors.getFieldErrors().stream()
                    .map(error -> new ApiFieldError(error.getField(), error.getDefaultMessage()));
        }
        String name = result.getMethodParameter().getParameterName();
        return result.getResolvableErrors().stream()
                .map(error -> new ApiFieldError(name, error.getDefaultMessage()));
    }

    /**
     * Handles a missing body, broken JSON, or a value of the wrong type such as an unknown enum.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 400 response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(HttpMessageNotReadableException ex,
                                                                  HttpServletRequest request) {
        return clientError(ErrorCode.MALFORMED_REQUEST,
                "Request body is missing, is not valid JSON, or has a value of the wrong type", request, null);
    }

    /**
     * Handles a URL value of the wrong type, for example {@code /employees/abc} for a number id.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 400 response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                HttpServletRequest request) {
        return clientError(ErrorCode.MALFORMED_REQUEST,
                "Invalid value for parameter '%s'".formatted(ex.getName()), request, null);
    }

    /**
     * Handles a request to a URL that has no endpoint.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 404 response
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoEndpoint(NoResourceFoundException ex,
                                                              HttpServletRequest request) {
        return clientError(ErrorCode.ENDPOINT_NOT_FOUND, "No endpoint at this URL", request, null);
    }

    /**
     * Handles an HTTP method the endpoint does not support.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 405 response
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex,
                                                                    HttpServletRequest request) {
        return clientError(ErrorCode.METHOD_NOT_ALLOWED,
                "Method %s is not allowed here".formatted(ex.getMethod()), request, null);
    }

    /**
     * Handles a body sent with the wrong content type, for example plain text instead of JSON.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 415 response
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaType(HttpMediaTypeNotSupportedException ex,
                                                             HttpServletRequest request) {
        return clientError(ErrorCode.UNSUPPORTED_MEDIA_TYPE,
                "Content type must be application/json", request, null);
    }

    /**
     * Handles two requests that get in each other's way: both save the same unique value (a
     * constraint refuses the second), or both change the same row (its version no longer matches).
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 409 response
     */
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ApiResponse<Void>> handleDataConflict(DataAccessException ex,
                                                                HttpServletRequest request) {
        return clientError(ErrorCode.DATA_CONFLICT, "This change conflicts with existing data. Load it again and retry", request, null);
    }

    /**
     * Handles a logged-in caller whose role may not do this, refused by {@code @PreAuthorize}.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 403 response
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex,
                                                                HttpServletRequest request) {
        return clientError(ErrorCode.ACCESS_DENIED, "You are not allowed to do this", request, null);
    }

    /**
     * Last safety net for anything not handled above. Logs the full stack trace and hides
     * the details from the client.
     *
     * @param ex      the exception
     * @param request the current request
     * @return a 500 response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        ErrorCode code = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(code.getStatus())
                .body(ApiResponse.failure(code, "Something went wrong. Please try again later.",
                        request.getRequestURI(), null));
    }

    /**
     * Logs a client error as WARN and builds its response.
     *
     * @param code    the kind of error
     * @param message the message for the client
     * @param request the current request
     * @param errors  the field errors, or {@code null}
     * @return the response with the status of the error code
     */
    private ResponseEntity<ApiResponse<Void>> clientError(ErrorCode code, String message,
                                                          HttpServletRequest request,
                                                          List<ApiFieldError> errors) {
        log.warn("{} on {} {}: {}", code, request.getMethod(), request.getRequestURI(), message);
        return ResponseEntity.status(code.getStatus())
                .body(ApiResponse.failure(code, message, request.getRequestURI(), errors));
    }
}
