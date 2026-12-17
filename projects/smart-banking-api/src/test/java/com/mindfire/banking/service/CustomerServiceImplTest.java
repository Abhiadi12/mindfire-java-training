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
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CustomerServiceImpl}. The repositories and the password encoder are
 * Mockito mocks, so no database or BCrypt work happens.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    private static final CreateCustomerRequest REQUEST =
            new CreateCustomerRequest("Asha Rao", "Asha@Example.com", "9876543210", "Asha@2026");

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Captor
    private ArgumentCaptor<Customer> customerCaptor;

    @Captor
    private ArgumentCaptor<AppUser> appUserCaptor;

    /**
     * A new customer is saved with a lowercase email, and gets a CUSTOMER login whose
     * password is the encoder's hash, never the plain text.
     */
    @Test
    void createCustomerSavesCustomerAndHashedLogin() {
        when(customerRepository.save(any(Customer.class))).thenReturn(TestData.customer(1L));
        when(passwordEncoder.encode("Asha@2026")).thenReturn("hashed-password");

        CustomerResponse response = customerService.createCustomer(REQUEST);

        assertThat(response.id()).isEqualTo(1L);
        verify(customerRepository).save(customerCaptor.capture());
        assertThat(customerCaptor.getValue().getEmail()).isEqualTo("asha@example.com");

        verify(appUserRepository).save(appUserCaptor.capture());
        AppUser login = appUserCaptor.getValue();
        assertThat(login.getUsername()).isEqualTo("asha@example.com");
        assertThat(login.getPasswordHash()).isEqualTo("hashed-password");
        assertThat(login.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(login.getCustomerId()).isEqualTo(1L);
    }

    /**
     * A used email is refused before anything is saved.
     */
    @Test
    void createCustomerRejectsUsedEmail() {
        when(customerRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(REQUEST))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("email");

        verify(customerRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    /**
     * An email already used as a login (for example the admin's) is refused too.
     */
    @Test
    void createCustomerRejectsEmailUsedByALogin() {
        when(appUserRepository.existsByUsername("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(REQUEST))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("email");
    }

    /**
     * A used phone is refused.
     */
    @Test
    void createCustomerRejectsUsedPhone() {
        when(customerRepository.existsByPhone("9876543210")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(REQUEST))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("phone");

        verify(customerRepository, never()).save(any());
    }

    /**
     * Finding a customer returns its DTO.
     */
    @Test
    void getCustomerReturnsTheCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1L)));

        assertThat(customerService.getCustomer(1L).fullName()).isEqualTo("Asha Rao");
    }

    /**
     * An unknown id is a 404.
     */
    @Test
    void getCustomerThrowsWhenMissing() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found with id: 99");
    }

    /**
     * Listing maps every customer.
     */
    @Test
    void getAllCustomersMapsEveryRow() {
        when(customerRepository.findAll()).thenReturn(List.of(TestData.customer(2L), TestData.customer(1L)));

        assertThat(customerService.getAllCustomers())
                .extracting(CustomerResponse::id)
                .containsExactly(2L, 1L);
    }
}
