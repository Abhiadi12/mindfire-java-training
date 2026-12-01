package com.mindfire.banking.service;

import com.mindfire.banking.dto.AccountResponse;
import com.mindfire.banking.dto.CreateAccountRequest;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.entity.Customer;
import com.mindfire.banking.entity.Transaction;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.CustomerRepository;
import com.mindfire.banking.repository.TransactionRepository;
import com.mindfire.banking.util.AccountNumberGenerator;
import com.mindfire.banking.util.IdGenerator;
import java.time.LocalDateTime;

/**
 * Applies the account rules: the customer must exist, may own only one account,
 * and the opening balance must meet the account type's minimum.
 *
 * <p>
 * It uses several repositories because the rule spans several entities. All accounts are
 * opened in the bank passed in from Main, since the app has one bank for now.
 * A non-zero opening balance is recorded as the account's first DEPOSIT transaction.
 */
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final Bank bank;
    private final IdGenerator accountIdGenerator;
    private final AccountNumberGenerator accountNumberGenerator;
    private final IdGenerator transactionIdGenerator;

    /**
     * @param accountRepository      where accounts are stored
     * @param customerRepository     used to check that the customer exists
     * @param transactionRepository  where the opening deposit is recorded
     * @param bank                   the bank every account is opened in
     * @param accountIdGenerator     gives internal account ids (ACC-1, ACC-2, ...)
     * @param accountNumberGenerator gives account numbers shown to customers
     * @param transactionIdGenerator gives transaction ids; shared with TransactionService
     */
    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerRepository customerRepository,
                              TransactionRepository transactionRepository,
                              Bank bank,
                              IdGenerator accountIdGenerator,
                              AccountNumberGenerator accountNumberGenerator,
                              IdGenerator transactionIdGenerator) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.bank = bank;
        this.accountIdGenerator = accountIdGenerator;
        this.accountNumberGenerator = accountNumberGenerator;
        this.transactionIdGenerator = transactionIdGenerator;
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

        accountRepository.save(account);
        recordOpeningDeposit(account);
        return AccountResponse.from(account);
    }

    /**
     * Records the opening balance as a DEPOSIT, so the history explains where the money came from.
     * A zero opening balance (allowed for CURRENT accounts) records nothing.
     */
    private void recordOpeningDeposit(Account account) {
        if (account.getBalance().signum() == 0) {
            return;
        }
        transactionRepository.save(Transaction.success(
                transactionIdGenerator.nextId(),
                account.getId(),
                TransactionType.DEPOSIT,
                account.getBalance(),
                account.getBalance(),
                null,
                null,
                account.getOpenedAt()));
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
