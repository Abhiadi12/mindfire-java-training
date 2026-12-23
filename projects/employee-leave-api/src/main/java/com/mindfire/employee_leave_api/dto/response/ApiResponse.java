package com.mindfire.employee_leave_api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mindfire.employee_leave_api.exception.ErrorCode;

import java.time.Instant;
import java.util.List;

/**
 * The single JSON shape every endpoint returns, for success and for failure.
 *
 * <p>
 * Fields that are {@code null} are left out of the JSON, so a success response has no
 * {@code errorCode} and a failure response has no {@code data}.
 *
 * @param success   {@code true} if the request worked
 * @param message   a short, human-readable result
 * @param data      the payload on success, for example an employee
 * @param errorCode the kind of error on failure
 * @param errors    the fields that failed validation, if any
 * @param path      the request URL on failure, to help with debugging
 * @param timestamp when the response was created, in UTC
 * @param <T>       the type of the payload
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        ErrorCode errorCode,
        List<ApiFieldError> errors,
        String path,
        Instant timestamp) {

    /**
     * Builds a success response with a payload.
     *
     * @param message what happened, for example {@code Employee created}
     * @param data    the payload
     * @param <T>     the type of the payload
     * @return the response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null, null, null, Instant.now());
    }

    /**
     * Builds a success response without a payload.
     *
     * @param message what happened, for example {@code Logged out}
     * @return the response
     */
    public static ApiResponse<Void> success(String message) {
        return success(message, null);
    }

    /**
     * Builds a failure response.
     *
     * @param errorCode the kind of error
     * @param message   what went wrong
     * @param path      the request URL
     * @param errors    the fields that failed validation, or {@code null}
     * @return the response
     */
    public static ApiResponse<Void> failure(ErrorCode errorCode, String message, String path,
                                            List<ApiFieldError> errors) {
        return new ApiResponse<>(false, message, null, errorCode, errors, path, Instant.now());
    }
}
