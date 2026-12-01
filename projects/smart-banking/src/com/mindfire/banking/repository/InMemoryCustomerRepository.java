package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Customer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps customers in a Map while the app runs. Data is lost when the app stops.
 *
 * <p>
 * LinkedHashMap keeps the order in which customers were added, so lists come
 * out in that order.
 */
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customers = new LinkedHashMap<>();

    @Override
    public Customer save(Customer customer) {
        customers.put(customer.getId(), customer);
        return customer;
    }

    @Override
    public boolean existsByEmail(String email) {
        String emailLower = email.strip().toLowerCase();
        return customers.values().stream()
                .anyMatch(c -> c.getEmail().equals(emailLower));
    }

    @Override
    public List<Customer> findAll() {
        return customers.values().stream()
                .toList();
    }

    @Override
    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }
}
