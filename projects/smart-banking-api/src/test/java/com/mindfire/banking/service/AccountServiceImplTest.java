package com.mindfire.banking.service;

import com.mindfire.banking.config.BankingProperties;
import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.entity.Account;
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
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AccountServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private BankRepository bankRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @Captor
    private ArgumentCaptor<Account> accountCaptor;

    @Captor
    private ArgumentCaptor<TransactionRecord> recordCaptor;

    private AccountServiceImpl accountService;

    /**
     * Builds the service by hand. {@link BankingProperties} is a simple value, so the test
     * passes a real one instead of a mock.
     */
    @BeforeEach
    void setUp() {
        BankingProperties properties = new BankingProperties("MFB", null, null);
        accountService = new AccountServiceImpl(accountRepository, customerRepository, bankRepository,
                transactionRecordRepository, properties);
    }

    /**
     * Opening an account inserts it, then sets the number built from the bank code and id,
     * then records the opening deposit, in that order.
     */
    @Test
    void openAccountInsertsNumbersAndRecordsDeposit() {
        givenCustomerWithoutAccount(1L);
        when(bankRepository.findByCode("MFB")).thenReturn(Optional.of(TestData.bank()));
        when(accountRepository.insert(any(Account.class))).thenReturn(7L);
        when(accountRepository.findById(7L)).thenReturn(Optional.of(
                TestData.account(7L, "MFB0000000007", 1L, AccountType.SAVINGS, "5000.00")));

        AccountResponse response = accountService.openAccount(
                new OpenAccountRequest(1L, AccountType.SAVINGS, new BigDecimal("5000.00")));

        assertThat(response.accountNumber()).isEqualTo("MFB0000000007");

        InOrder inOrder = inOrder(accountRepository, transactionRecordRepository);
        inOrder.verify(accountRepository).insert(accountCaptor.capture());
        inOrder.verify(accountRepository).assignAccountNumber(7L, "MFB0000000007");
        inOrder.verify(transactionRecordRepository).insert(recordCaptor.capture());

        assertThat(accountCaptor.getValue().getStatus()).isEqualTo(AccountStatus.ACTIVE);
        TransactionRecord deposit = recordCaptor.getValue();
        assertThat(deposit.getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(deposit.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(deposit.getAmount()).isEqualByComparingTo("5000.00");
        assertThat(deposit.getAccountId()).isEqualTo(7L);
    }

    /**
     * A CURRENT account opened with 0.00 moves no money, so no deposit is recorded.
     */
    @Test
    void openAccountWithZeroBalanceRecordsNoDeposit() {
        givenCustomerWithoutAccount(1L);
        when(bankRepository.findByCode("MFB")).thenReturn(Optional.of(TestData.bank()));
        when(accountRepository.insert(any(Account.class))).thenReturn(8L);
        when(accountRepository.findById(8L)).thenReturn(Optional.of(
                TestData.account(8L, "MFB0000000008", 1L, AccountType.CURRENT, "0.00")));

        accountService.openAccount(new OpenAccountRequest(1L, AccountType.CURRENT, new BigDecimal("0.00")));

        verifyNoInteractions(transactionRecordRepository);
    }

    /**
     * An unknown customer is a 404, and no account work starts.
     */
    @Test
    void openAccountRejectsUnknownCustomer() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.openAccount(
                new OpenAccountRequest(99L, AccountType.SAVINGS, new BigDecimal("5000.00"))))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(accountRepository, bankRepository, transactionRecordRepository);
    }

    /**
     * A customer can have only one account.
     */
    @Test
    void openAccountRejectsSecondAccount() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1L)));
        when(accountRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> accountService.openAccount(
                new OpenAccountRequest(1L, AccountType.SAVINGS, new BigDecimal("5000.00"))))
                .isInstanceOf(DuplicateResourceException.class);

        verify(accountRepository, never()).insert(any());
    }

    /**
     * A SAVINGS account below 1000.00 is refused with the minimum in the message.
     */
    @Test
    void openAccountRejectsBalanceBelowMinimum() {
        givenCustomerWithoutAccount(1L);

        assertThatThrownBy(() -> accountService.openAccount(
                new OpenAccountRequest(1L, AccountType.SAVINGS, new BigDecimal("999.99"))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("1000.00");

        verify(accountRepository, never()).insert(any());
    }

    /**
     * A missing bank row is a setup problem, not a client error.
     */
    @Test
    void openAccountFailsWhenBankIsMissing() {
        givenCustomerWithoutAccount(1L);
        when(bankRepository.findByCode("MFB")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.openAccount(
                new OpenAccountRequest(1L, AccountType.SAVINGS, new BigDecimal("5000.00"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("MFB");
    }

    /**
     * Looking up an account returns its DTO.
     */
    @Test
    void getAccountReturnsTheAccount() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));

        assertThat(accountService.getAccount(TestData.ACCOUNT_NUMBER).balance()).isEqualByComparingTo("5000");
    }

    /**
     * An unknown account number is a 404.
     */
    @Test
    void getAccountThrowsWhenMissing() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccount(TestData.ACCOUNT_NUMBER))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    /**
     * Stubs a customer that exists and has no account yet.
     *
     * @param customerId the customer id
     */
    private void givenCustomerWithoutAccount(Long customerId) {
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(TestData.customer(customerId)));
        when(accountRepository.existsByCustomerId(customerId)).thenReturn(false);
    }
}
