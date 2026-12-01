package com.mindfire.banking.service;

import com.mindfire.banking.dto.CreateCustomerRequest;
import com.mindfire.banking.dto.CustomerResponse;
import com.mindfire.banking.entity.Customer;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.repository.CustomerRepository;
import com.mindfire.banking.util.IdGenerator;
import com.mindfire.banking.validation.CustomerValidator;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Applies the customer rules: check the input, refuse duplicate emails, then
 * save.
 *
 * <p>
 * Every dependency comes in through the constructor (dependency injection),
 * so this class never creates its own repository, validator or id generator.
 */
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerValidator customerValidator;
    private final IdGenerator customerIdGenerator;

    /**
     * @param customerRepository  where customers are stored
     * @param customerValidator   checks name, email and phone formats
     * @param customerIdGenerator gives new customer ids
     */
    public CustomerServiceImpl(CustomerRepository customerRepository,
            CustomerValidator customerValidator,
            IdGenerator customerIdGenerator) {
        this.customerRepository = customerRepository;
        this.customerValidator = customerValidator;
        this.customerIdGenerator = customerIdGenerator;
    }

    @Override
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        customerValidator.validate(request);

        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Customer", "email", request.email().strip().toLowerCase());
        }

        Customer customer = new Customer(
                customerIdGenerator.nextId(),
                request.fullName(),
                request.email(),
                request.phone(),
                LocalDateTime.now());

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }
}
