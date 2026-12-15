package com.mindfire.banking.dto.response;

import com.mindfire.banking.entity.Customer;

import java.time.LocalDateTime;

/**
 * Customer data sent back to the client.
 *
 * @param id        the customer id
 * @param fullName  the full name
 * @param email     the email address
 * @param phone     the mobile number
 * @param createdAt when the customer was created
 */
public record CustomerResponse(Long id, String fullName, String email, String phone, LocalDateTime createdAt) {

    /**
     * Copies the fields of an entity into a response.
     *
     * @param customer the entity
     * @return the response
     */
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getEmail(),
                customer.getPhone(), customer.getCreatedAt());
    }
}
