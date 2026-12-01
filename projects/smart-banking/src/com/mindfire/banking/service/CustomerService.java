package com.mindfire.banking.service;

import com.mindfire.banking.dto.CreateCustomerRequest;
import com.mindfire.banking.dto.CustomerResponse;
import java.util.List;

/**
 * Customer use cases offered to the controller.
 * The controller depends on this interface, not on the class that implements
 * it.
 */
public interface CustomerService {

    /**
     * Registers a new customer.
     *
     * @param request name, email and phone typed by the user
     * @return the created customer, including the new id
     * @throws com.mindfire.banking.exception.BadInputException          if a field
     *                                                                   has a wrong
     *                                                                   format
     * @throws com.mindfire.banking.exception.DuplicateResourceException if the
     *                                                                   email is
     *                                                                   already
     *                                                                   used
     */
    CustomerResponse createCustomer(CreateCustomerRequest request);

    /**
     * Returns all customers, in the order they were created.
     *
     * @return the customers; empty if there are none
     */
    List<CustomerResponse> getAllCustomers();
}
