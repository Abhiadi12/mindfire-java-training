package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TransactionServiceImpl}: what happens around a money movement, such as
 * saving a FAILED record when a rule refuses it.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    private static final BigDecimal AMOUNT = new BigDecimal("500.00");

    @Mock
    private TransactionExecutor transactionExecutor;

    @Mock
    private FailedTransactionRecorder failedTransactionRecorder;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    /**
     * A successful deposit returns the saved record with the account number.
     */
    @Test
    void depositReturnsTheSavedRecord() {
        when(transactionExecutor.deposit(TestData.ACCOUNT_NUMBER, AMOUNT))
                .thenReturn(TestData.transactionRecord(1L, TransactionType.DEPOSIT, "500.00", "5500.00"));

        TransactionResponse response = transactionService.deposit(TestData.ACCOUNT_NUMBER, AMOUNT);

        assertThat(response.accountNumber()).isEqualTo(TestData.ACCOUNT_NUMBER);
        assertThat(response.balanceAfter()).isEqualByComparingTo("5500.00");
        verifyNoInteractions(failedTransactionRecorder);
    }

    /**
     * When a rule refuses a withdrawal, a FAILED record is saved with the reason, and the same
     * exception still reaches the caller.
     */
    @Test
    void refusedWithdrawalIsRecordedAndRethrown() {
        BusinessRuleException refusal = new BusinessRuleException("Insufficient balance");
        when(transactionExecutor.withdraw(TestData.ACCOUNT_NUMBER, AMOUNT)).thenThrow(refusal);

        assertThatThrownBy(() -> transactionService.withdraw(TestData.ACCOUNT_NUMBER, AMOUNT)).isSameAs(refusal);

        verify(failedTransactionRecorder).record(TestData.ACCOUNT_NUMBER, TransactionType.WITHDRAWAL, AMOUNT,
                null, "Insufficient balance");
    }

    /**
     * A 404 is not a refused attempt on a real account, so no FAILED record is saved.
     */
    @Test
    void notFoundIsNotRecordedAsFailed() {
        when(transactionExecutor.withdraw(TestData.ACCOUNT_NUMBER, AMOUNT))
                .thenThrow(new ResourceNotFoundException("Account", "number", TestData.ACCOUNT_NUMBER));

        assertThatThrownBy(() -> transactionService.withdraw(TestData.ACCOUNT_NUMBER, AMOUNT))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(failedTransactionRecorder, never()).record(anyString(), any(), any(), any(), anyString());
    }

    /**
     * A transfer to the same account is refused before any money logic runs.
     */
    @Test
    void transferToSameAccountIsBadInput() {
        TransferRequest request = new TransferRequest(TestData.ACCOUNT_NUMBER, TestData.ACCOUNT_NUMBER, AMOUNT);

        assertThatThrownBy(() -> transactionService.transfer(request)).isInstanceOf(BadInputException.class);

        verifyNoInteractions(transactionExecutor, failedTransactionRecorder);
    }

    /**
     * A refused transfer is recorded on the sender with the receiver as counterparty.
     */
    @Test
    void refusedTransferIsRecordedOnTheSender() {
        TransferRequest request = new TransferRequest(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER, AMOUNT);
        when(transactionExecutor.transfer(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER, AMOUNT))
                .thenThrow(new BusinessRuleException("Insufficient balance"));

        assertThatThrownBy(() -> transactionService.transfer(request)).isInstanceOf(BusinessRuleException.class);

        verify(failedTransactionRecorder).record(TestData.ACCOUNT_NUMBER, TransactionType.TRANSFER_OUT, AMOUNT,
                TestData.OTHER_ACCOUNT_NUMBER, "Insufficient balance");
    }

    /**
     * A successful transfer returns the sender's side.
     */
    @Test
    void transferReturnsTheSenderSide() {
        TransferRequest request = new TransferRequest(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER, AMOUNT);
        var transferOut = TestData.transactionRecord(3L, TransactionType.TRANSFER_OUT, "500.00", "4500.00");
        transferOut.setCounterpartyAccountNumber(TestData.OTHER_ACCOUNT_NUMBER);
        when(transactionExecutor.transfer(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER, AMOUNT))
                .thenReturn(transferOut);

        assertThat(transactionService.transfer(request).toAccountNumber()).isEqualTo(TestData.OTHER_ACCOUNT_NUMBER);
    }

    /**
     * Page 2 of size 10 skips 20 rows, and the totals come from the count query.
     */
    @Test
    void historyTurnsPageIntoOffset() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));
        when(transactionRecordRepository.findByAccountId(1L, 10, 20L)).thenReturn(List.of(
                TestData.transactionRecord(21L, TransactionType.DEPOSIT, "10.00", "5000.00")));
        when(transactionRecordRepository.countByAccountId(1L)).thenReturn(21L);

        PageResponse<TransactionResponse> page = transactionService.getHistory(TestData.ACCOUNT_NUMBER, 2, 10);

        assertThat(page.content()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(21L);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    /**
     * History of an unknown account is a 404.
     */
    @Test
    void historyOfUnknownAccountIsNotFound() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getHistory(TestData.ACCOUNT_NUMBER, 0, 20))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(transactionRecordRepository);
    }
}
