package com.mindfire.banking.service;

import com.mindfire.banking.dto.AccountResponse;
import com.mindfire.banking.dto.CreateAccountRequest;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.entity.Customer;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.CustomerRepository;
import com.mindfire.banking.util.AccountNumberGenerator;
import com.mindfire.banking.util.IdGenerator;
import java.time.LocalDateTime;

/**
 * Applies the account rules: the customer must exist, may own only one account,
 * and the opening balance must meet the account type's minimum.
 *
 * <p>
 * It uses two repositories because the rule spans two entities. All accounts are opened
 * in the bank passed in from Main, since the app has one bank for now.
 */
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final Bank bank;
    private final IdGenerator accountIdGenerator;
    private final AccountNumberGenerator accountNumberGenerator;

    /**
     * @param accountRepository      where accounts are stored
     * @param customerRepository     used to check that the customer exists
     * @param bank                   the bank every account is opened in
     * @param accountIdGenerator     gives internal account ids (ACC-1, ACC-2, ...)
     * @param accountNumberGenerator gives account numbers shown to customers
     */
    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerRepository customerRepository,
                              Bank bank,
                              IdGenerator accountIdGenerator,
                              AccountNumberGenerator accountNumberGenerator) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.bank = bank;
        this.accountIdGenerator = accountIdGenerator;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Override
    public AccountResponse createAccount(CreateAccountRequest request) {
        if (request.customerId() == null || request.customerId().isBlank()) {
            throw new BadInputException("Customer ID is required");
        }
        if (request.type() == null) {
            throw new BadInputException("Account type is required");
        }

        String customerId = request.customerId().strip().toUpperCase();
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        if (accountRepository.existsByCustomerId(customer.getId())) {
            throw new DuplicateResourceException("Account", "customer", customer.getId());
        }

        Account.checkOpeningBalance(request.type(), request.openingBalance());

        Account account = new Account(
                accountIdGenerator.nextId(),
                accountNumberGenerator.nextAccountNumber(),
                customer.getId(),
                bank.getId(),
                request.type(),
                request.openingBalance(),
                LocalDateTime.now());

        return AccountResponse.from(accountRepository.save(account));
    }

    @Override
    public AccountResponse getAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BadInputException("Account number is required");
        }

        String number = accountNumber.strip().toUpperCase();
        Account account = accountRepository.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Account", number));

        return AccountResponse.from(account);
    }
}
