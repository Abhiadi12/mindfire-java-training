package com.mindfire.banking.service;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FailedTransactionRecorder}.
 */
@ExtendWith(MockitoExtension.class)
class FailedTransactionRecorderTest {

    private static final BigDecimal AMOUNT = new BigDecimal("9000.00");

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @InjectMocks
    private FailedTransactionRecorder recorder;

    /**
     * A FAILED record keeps the unchanged balance and the reason.
     */
    @Test
    void recordSavesFailedRowWithUnchangedBalance() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));

        recorder.record(TestData.ACCOUNT_NUMBER, TransactionType.WITHDRAWAL, AMOUNT, null, "Insufficient balance");

        ArgumentCaptor<TransactionRecord> captor = ArgumentCaptor.forClass(TransactionRecord.class);
        verify(transactionRecordRepository).insert(captor.capture());
        TransactionRecord failed = captor.getValue();
        assertThat(failed.getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(failed.getBalanceAfter()).isEqualByComparingTo("5000.00");
        assertThat(failed.getFailureReason()).isEqualTo("Insufficient balance");
    }

    /**
     * No account means nothing to attach the record to.
     */
    @Test
    void recordSkipsUnknownAccount() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.empty());

        recorder.record(TestData.ACCOUNT_NUMBER, TransactionType.WITHDRAWAL, AMOUNT, null, "reason");

        verifyNoInteractions(transactionRecordRepository);
    }

    /**
     * If saving the FAILED row breaks, the error is logged and swallowed, so the client still
     * gets the real reason (for example 422) instead of a 500.
     */
    @Test
    void recordNeverThrows() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));
        when(transactionRecordRepository.insert(any())).thenThrow(new DataAccessResourceFailureException("DB down"));

        assertThatCode(() -> recorder.record(TestData.ACCOUNT_NUMBER, TransactionType.WITHDRAWAL, AMOUNT, null, "r"))
                .doesNotThrowAnyException();
    }
}
