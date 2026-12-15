package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Reads and writes customers in the database.
 */
public interface CustomerRepository {

    /**
     * Inserts a new customer.
     *
     * @param customer the customer to insert, without an id
     * @return the saved customer, with its id and creation time
     */
    Customer save(Customer customer);

    /**
     * Finds a customer by id.
     *
     * @param id the customer id
     * @return the customer, or empty if none has this id
     */
    Optional<Customer> findById(Long id);

    /**
     * Returns all customers, newest first.
     *
     * @return the customers, or an empty list
     */
    List<Customer> findAll();

    /**
     * Checks whether an email is already used.
     *
     * @param email the email, in lowercase
     * @return {@code true} if a customer has this email
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether a phone number is already used.
     *
     * @param phone the phone number
     * @return {@code true} if a customer has this phone number
     */
    boolean existsByPhone(String phone);
}
