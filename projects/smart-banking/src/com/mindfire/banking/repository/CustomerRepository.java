package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Customer;
import java.util.List;
import java.util.Optional;

/**
 * Stores customers and finds them again.
 * It says what can be done, not how; the in-memory class decides how.
 */
public interface CustomerRepository {

    /**
     * Saves a new customer or replaces an existing one with the same id.
     *
     * @param customer the customer to store
     * @return the stored customer
     */
    Customer save(Customer customer);

    /**
     * Checks if any customer already uses this email (case does not matter).
     *
     * @param email the email to look for
     * @return true if it is already taken
     */
    boolean existsByEmail(String email);

    /**
     * Returns every customer, in the order they were added.
     *
     * @return a read-only list; empty if there are no customers
     */
    List<Customer> findAll();

    /**
     * Finds a customer by id.
     *
     * @param id the customer id, for example "CUS-1"
     * @return the customer, or empty if no customer has this id
     */
    Optional<Customer> findById(String id);
}
