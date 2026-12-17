package com.mindfire.banking.service;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TransactionExecutor}: the balance maths, the rules and the lock order.
 * The row locks themselves are MySQL's job, so here we only check that the locking query is
 * the one called, and in which order.
 */
@ExtendWith(MockitoExtension.class)
class TransactionExecutorTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @InjectMocks
    private TransactionExecutor transactionExecutor;

    @Captor
    private ArgumentCaptor<TransactionRecord> recordCaptor;

    /**
     * A deposit adds the amount and saves a DEPOSIT record with the new balance.
     */
    @Test
    void depositAddsToTheLockedBalance() {
        givenLockedAccount(savings(1L, TestData.ACCOUNT_NUMBER, "5000.00"));
        givenSavedRecord(10L);

        transactionExecutor.deposit(TestData.ACCOUNT_NUMBER, new BigDecimal("500.00"));

        verify(accountRepository).updateBalance(1L, new BigDecimal("5500.00"));
        verify(transactionRecordRepository).insert(recordCaptor.capture());
        assertThat(recordCaptor.getValue().getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(recordCaptor.getValue().getBalanceAfter()).isEqualByComparingTo("5500.00");
    }

    /**
     * A withdrawal that keeps the minimum balance goes through.
     */
    @Test
    void withdrawSubtractsFromTheLockedBalance() {
        givenLockedAccount(savings(1L, TestData.ACCOUNT_NUMBER, "5000.00"));
        givenSavedRecord(11L);

        transactionExecutor.withdraw(TestData.ACCOUNT_NUMBER, new BigDecimal("4000.00"));

        verify(accountRepository).updateBalance(1L, new BigDecimal("1000.00"));
    }

    /**
     * A withdrawal below the minimum is refused and nothing is written.
     */
    @Test
    void withdrawRefusesToGoBelowMinimum() {
        givenLockedAccount(savings(1L, TestData.ACCOUNT_NUMBER, "5000.00"));

        assertThatThrownBy(() -> transactionExecutor.withdraw(TestData.ACCOUNT_NUMBER, new BigDecimal("4000.01")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Insufficient balance");

        verify(accountRepository, never()).updateBalance(any(), any());
        verify(transactionRecordRepository, never()).insert(any());
    }

    /**
     * A CLOSED account takes no deposits.
     */
    @Test
    void closedAccountIsRefused() {
        Account closed = savings(1L, TestData.ACCOUNT_NUMBER, "5000.00");
        closed.setStatus(AccountStatus.CLOSED);
        givenLockedAccount(closed);

        assertThatThrownBy(() -> transactionExecutor.deposit(TestData.ACCOUNT_NUMBER, BigDecimal.TEN))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("CLOSED");
    }

    /**
     * An unknown account is a 404.
     */
    @Test
    void unknownAccountIsNotFound() {
        when(accountRepository.findByAccountNumberForUpdate(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionExecutor.deposit(TestData.ACCOUNT_NUMBER, BigDecimal.TEN))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    /**
     * Even when money goes from ...02 to ...01, ...01 is locked first. Every transfer locks in
     * the same order, so two opposite transfers can never wait on each other (no deadlock).
     */
    @Test
    void transferLocksAccountsInAccountNumberOrder() {
        givenLockedAccount(savings(1L, TestData.ACCOUNT_NUMBER, "5000.00"));
        givenLockedAccount(savings(2L, TestData.OTHER_ACCOUNT_NUMBER, "5000.00"));
        givenSavedRecord(20L);

        transactionExecutor.transfer(TestData.OTHER_ACCOUNT_NUMBER, TestData.ACCOUNT_NUMBER, new BigDecimal("500.00"));

        InOrder inOrder = inOrder(accountRepository);
        inOrder.verify(accountRepository).findByAccountNumberForUpdate(TestData.ACCOUNT_NUMBER);
        inOrder.verify(accountRepository).findByAccountNumberForUpdate(TestData.OTHER_ACCOUNT_NUMBER);
    }

    /**
     * A transfer moves the money and saves OUT and IN records that share one reference.
     */
    @Test
    void transferMovesMoneyAndLinksBothRecords() {
        givenLockedAccount(savings(1L, TestData.ACCOUNT_NUMBER, "5000.00"));
        givenLockedAccount(savings(2L, TestData.OTHER_ACCOUNT_NUMBER, "2000.00"));
        givenSavedRecord(20L);

        transactionExecutor.transfer(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER, new BigDecimal("500.00"));

        verify(accountRepository).updateBalance(1L, new BigDecimal("4500.00"));
        verify(accountRepository).updateBalance(2L, new BigDecimal("2500.00"));

        verify(transactionRecordRepository, times(2)).insert(recordCaptor.capture());
        List<TransactionRecord> records = recordCaptor.getAllValues();
        assertThat(records).extracting(TransactionRecord::getType)
                .containsExactly(TransactionType.TRANSFER_OUT, TransactionType.TRANSFER_IN);
        assertThat(records.get(0).getReferenceId()).isEqualTo(records.get(1).getReferenceId());
        assertThat(records.get(0).getCounterpartyAccountNumber()).isEqualTo(TestData.OTHER_ACCOUNT_NUMBER);
    }

    /**
     * A SAVINGS account; the customer id is the same as the account id.
     *
     * @param id            account id
     * @param accountNumber account number
     * @param balance       balance
     * @return the account
     */
    private static Account savings(Long id, String accountNumber, String balance) {
        return TestData.account(id, accountNumber, id, AccountType.SAVINGS, balance);
    }

    /**
     * Makes the locking query return this account.
     *
     * @param account the account
     */
    private void givenLockedAccount(Account account) {
        when(accountRepository.findByAccountNumberForUpdate(account.getAccountNumber()))
                .thenReturn(Optional.of(account));
    }

    /**
     * Makes inserts return this id and reading it back return a record.
     *
     * @param id the record id
     */
    private void givenSavedRecord(Long id) {
        when(transactionRecordRepository.insert(any(TransactionRecord.class))).thenReturn(id);
        when(transactionRecordRepository.findById(id)).thenReturn(Optional.of(
                TestData.transactionRecord(id, TransactionType.DEPOSIT, "1.00", "1.00")));
    }
}
