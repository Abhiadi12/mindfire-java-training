package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.CreateCustomerRequest;
import com.mindfire.banking.dto.response.CustomerResponse;
import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.entity.Customer;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AppUserRepository;
import com.mindfire.banking.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Default {@link CustomerService}.
 *
 * <p>
 * Logs only customer ids, never emails, phone numbers or passwords.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private static final String CUSTOMER = "Customer";

    private final CustomerRepository customerRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Lowercases the email so {@code A@B.com} and {@code a@b.com} count as the same,
     * checks for duplicates, then saves the customer and their login.
     *
     * <p>
     * The login uses the email as username and stores only the BCrypt hash of the password.
     * Both rows are written in one transaction: if the login fails, the customer is not saved either.
     *
     * @param request the validated request
     * @return the created customer
     */
    @Override
    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        String phone = request.phone();

        if (customerRepository.existsByEmail(email) || appUserRepository.existsByUsername(email)) {
            throw new DuplicateResourceException(CUSTOMER, "email");
        }
        if (customerRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException(CUSTOMER, "phone");
        }

        Customer saved = customerRepository.save(Customer.builder()
                .fullName(request.fullName())
                .email(email)
                .phone(phone)
                .build());

        appUserRepository.save(AppUser.builder()
                .username(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.CUSTOMER)
                .customerId(saved.getId())
                .build());
        log.info("Customer created with id {} and a login", saved.getId());
        return CustomerResponse.from(saved);
    }

    /**
     * Returns one customer.
     *
     * @param id the customer id
     * @return the customer
     */
    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return customerRepository.findById(id)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER, "id", id));
    }

    /**
     * Returns all customers, newest first.
     *
     * @return the customers, or an empty list
     */
    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }
}
