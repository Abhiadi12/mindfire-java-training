package com.mindfire.banking.service;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.BankRepository;
import com.mindfire.banking.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default {@link AccountService}.
 *
 * <p>
 * Account numbers are the bank code followed by the account id padded to 10 digits,
 * for example {@code MFB0000000001}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private static final String ACCOUNT_NUMBER_FORMAT = "%s%010d";

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BankRepository bankRepository;
    private final BankingProperties bankingProperties;

    /**
     * Checks the customer and the opening balance, inserts the account, then sets its
     * account number. Both writes run in one transaction: if the second fails, the first
     * is rolled back, so no account is ever saved without a number.
     *
     * @param request the validated request
     * @return the new account
     */
    @Override
    @Transactional
    public AccountResponse openAccount(OpenAccountRequest request) {
        Long customerId = request.customerId();
        if (customerRepository.findById(customerId).isEmpty()) {
            throw new ResourceNotFoundException("Customer", "id", customerId);
        }
        if (accountRepository.existsByCustomerId(customerId)) {
            throw new DuplicateResourceException("Account", "customer");
        }
        AccountType type = request.accountType();
        if (request.openingBalance().compareTo(type.getMinimumBalance()) < 0) {
            throw new BusinessRuleException("Opening balance for a %s must be at least %s"
                    .formatted(type.getDisplayName(), type.getMinimumBalance()));
        }

        Bank bank = findConfiguredBank();
        Long id = accountRepository.insert(Account.builder()
                .customerId(customerId)
                .bankId(bank.getId())
                .accountType(type)
                .status(AccountStatus.ACTIVE)
                .balance(request.openingBalance())
                .build());
        String accountNumber = ACCOUNT_NUMBER_FORMAT.formatted(bank.getCode(), id);
        accountRepository.assignAccountNumber(id, accountNumber);

        log.info("Account {} opened for customer id {}", accountNumber, customerId);
        return AccountResponse.from(accountRepository.findById(id).orElseThrow());
    }

    /**
     * Returns one account.
     *
     * @param accountNumber the account number
     * @return the account
     */
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(AccountResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "number", accountNumber));
    }

    /**
     * Loads the bank named in {@code banking.bank-code}. A missing bank is a setup problem,
     * not a client error, so it ends up as a 500.
     *
     * @return the bank
     */
    private Bank findConfiguredBank() {
        String code = bankingProperties.bankCode();
        return bankRepository.findByCode(code)
                .orElseThrow(() -> new IllegalStateException("No bank found with code " + code));
    }
}
