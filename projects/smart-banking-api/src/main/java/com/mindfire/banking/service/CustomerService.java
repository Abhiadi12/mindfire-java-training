package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.CreateCustomerRequest;
import com.mindfire.banking.dto.response.CustomerResponse;

import java.util.List;

/**
 * Customer use cases: create a customer and look customers up.
 */
public interface CustomerService {

    /**
     * Creates a customer after checking that the email and phone are not taken.
     *
     * @param request the validated request
     * @return the created customer
     * @throws com.mindfire.banking.exception.DuplicateResourceException if the email or phone is taken
     */
    CustomerResponse createCustomer(CreateCustomerRequest request);

    /**
     * Returns one customer.
     *
     * @param id the customer id
     * @return the customer
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if no customer has this id
     */
    CustomerResponse getCustomer(Long id);

    /**
     * Returns all customers, newest first.
     *
     * @return the customers, or an empty list
     */
    List<CustomerResponse> getAllCustomers();
}
