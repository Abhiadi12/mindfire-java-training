package com.mindfire.leave.employee.dto.response;

/**
 * What the client may see of an admin.
 *
 * @param id    the admin id
 * @param name  the full name
 * @param email the email address
 */
public record AdminResponse(Long id, String name, String email) {
}
