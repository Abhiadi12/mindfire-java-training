package com.mindfire.employee_leave_api.dto.response;

/**
 * One field that failed validation, for example {@code email} with {@code must be a valid email}.
 *
 * <p>
 * The rejected value is left out on purpose, so passwords or phone numbers are never echoed back.
 *
 * @param field   the name of the request field
 * @param message why the value was rejected
 */
public record ApiFieldError(String field, String message) {
}
