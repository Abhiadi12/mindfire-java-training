package com.mindfire.banking.service;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Saves a FAILED transaction record when a banking rule refuses a money movement.
 *
 * <p>
 * It must be called only after the main transaction has rolled back. While that transaction
 * still holds the lock on the account row, this insert would wait for it forever, because
 * MySQL's foreign-key check needs to read that same row.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FailedTransactionRecorder {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    /**
     * Saves the FAILED record in its own new transaction, so it is committed on its own.
     * If saving fails, the error is only logged: it must never hide the real reason the
     * client should see.
     *
     * @param accountNumber the account the movement was tried on
     * @param type          the kind of movement
     * @param amount        the amount that was tried
     * @param counterparty  the other account of a transfer, or {@code null}
     * @param reason        why it was refused
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String accountNumber, TransactionType type, BigDecimal amount, String counterparty,
                       String reason) {
        try {
            accountRepository.findByAccountNumber(accountNumber).ifPresent(account ->
                    transactionRecordRepository.insert(TransactionRecord.builder()
                            .accountId(account.getId())
                            .type(type)
                            .status(TransactionStatus.FAILED)
                            .amount(amount)
                            .balanceAfter(account.getBalance())
                            .referenceId(UUID.randomUUID().toString())
                            .counterpartyAccountNumber(counterparty)
                            .failureReason(reason)
                            .build()));
        } catch (RuntimeException ex) {
            log.error("Could not save FAILED {} record for account {}", type, accountNumber, ex);
        }
    }
}
