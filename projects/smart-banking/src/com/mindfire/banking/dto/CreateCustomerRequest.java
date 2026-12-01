package com.mindfire.banking.dto;

/**
 * Details the user typed to create a customer, passed from the controller to
 * the service.
 *
 * @param fullName customer's full name
 * @param email    email address
 * @param phone    mobile number
 */
public record CreateCustomerRequest(String fullName, String email, String phone) {
}
