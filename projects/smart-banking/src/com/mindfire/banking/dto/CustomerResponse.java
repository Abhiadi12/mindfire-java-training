package com.mindfire.banking.dto;

import com.mindfire.banking.entity.Customer;

/**
 * Customer details sent back to the controller. The Customer entity itself
 * never leaves the service.
 *
 * @param id       customer id, for example "CUS-1"
 * @param fullName customer's full name
 * @param email    email address
 * @param phone    mobile number
 */
public record CustomerResponse(String id, String fullName, String email, String phone) {

    /**
     * Copies the fields the controller needs from a Customer.
     *
     * @param customer the entity
     * @return the response
     */
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(),
                customer.getEmail(), customer.getPhone());
    }
}
