package com.mindfire.banking.service;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.DuplicateResourceException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.BankRepository;
import com.mindfire.banking.repository.CustomerRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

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
    private final TransactionRecordRepository transactionRecordRepository;
    private final BankingProperties bankingProperties;

    /**
     * Checks the customer and the opening balance, inserts the account, sets its account
     * number, and records the opening balance as a deposit. All writes run in one
     * transaction: if any of them fails, all are rolled back, so there is never an account
     * without a number or a balance without its deposit record.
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
        recordOpeningDeposit(id, request.openingBalance());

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
     * Records the opening balance as a successful deposit, so the history explains where
     * the first balance came from. A zero opening balance (allowed for CURRENT) moves no
     * money, so it gets no record.
     *
     * @param accountId      the new account's id
     * @param openingBalance the opening balance
     */
    private void recordOpeningDeposit(Long accountId, BigDecimal openingBalance) {
        if (openingBalance.signum() == 0) {
            return;
        }
        transactionRecordRepository.insert(TransactionRecord.builder()
                .accountId(accountId)
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.SUCCESS)
                .amount(openingBalance)
                .balanceAfter(openingBalance)
                .referenceId(UUID.randomUUID().toString())
                .build());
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
