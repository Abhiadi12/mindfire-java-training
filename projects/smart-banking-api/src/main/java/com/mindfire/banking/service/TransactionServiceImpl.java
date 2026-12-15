package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.dto.response.TransferResponse;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

/**
 * Default {@link TransactionService}.
 *
 * <p>
 * The money movement methods are deliberately NOT {@code @Transactional}. They call
 * {@link TransactionExecutor}, whose transaction is fully finished (committed or rolled back)
 * when the call returns. Only then, if a banking rule refused the movement, they ask
 * {@link FailedTransactionRecorder} to save a FAILED record.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionExecutor transactionExecutor;
    private final FailedTransactionRecorder failedTransactionRecorder;
    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    /**
     * Adds money to an account.
     *
     * @param accountNumber the account number
     * @param amount        the amount to add
     * @return the transaction
     */
    @Override
    public TransactionResponse deposit(String accountNumber, BigDecimal amount) {
        TransactionRecord saved = execute(accountNumber, TransactionType.DEPOSIT, amount, null,
                () -> transactionExecutor.deposit(accountNumber, amount));
        return TransactionResponse.from(saved, accountNumber);
    }

    /**
     * Takes money from an account.
     *
     * @param accountNumber the account number
     * @param amount        the amount to take
     * @return the transaction
     */
    @Override
    public TransactionResponse withdraw(String accountNumber, BigDecimal amount) {
        TransactionRecord saved = execute(accountNumber, TransactionType.WITHDRAWAL, amount, null,
                () -> transactionExecutor.withdraw(accountNumber, amount));
        return TransactionResponse.from(saved, accountNumber);
    }

    /**
     * Moves money between two different accounts. A refused transfer is recorded as a
     * FAILED TRANSFER_OUT on the sender's account only, because no money reached the receiver.
     *
     * @param request the validated transfer request
     * @return the transfer, as seen by the sender
     */
    @Override
    public TransferResponse transfer(TransferRequest request) {
        String from = request.fromAccountNumber();
        String to = request.toAccountNumber();
        if (from.equals(to)) {
            throw new BadInputException("Cannot transfer to the same account");
        }
        TransactionRecord transferOut = execute(from, TransactionType.TRANSFER_OUT, request.amount(), to,
                () -> transactionExecutor.transfer(from, to, request.amount()));
        return TransferResponse.from(transferOut, from);
    }

    /**
     * Returns one page of an account's history. Runs in one read-only transaction, so the
     * count and the page come from the same snapshot of the data even if new transactions
     * are being saved at the same time.
     *
     * @param accountNumber the account number
     * @param page          the page number, starting at 0
     * @param size          the number of transactions per page
     * @return the page
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getHistory(String accountNumber, int page, int size) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "number", accountNumber));
        long offset = (long) page * size;
        List<TransactionResponse> content = transactionRecordRepository
                .findByAccountId(account.getId(), size, offset).stream()
                .map(transactionRecord -> TransactionResponse.from(transactionRecord, accountNumber))
                .toList();
        long total = transactionRecordRepository.countByAccountId(account.getId());
        return PageResponse.of(content, page, size, total);
    }

    /**
     * Runs one money movement. On a broken banking rule it saves a FAILED record, then
     * throws the same exception again so the client still gets a 422.
     *
     * @param accountNumber the account the movement starts from
     * @param type          the kind of movement
     * @param amount        the amount
     * @param counterparty  the other account of a transfer, or {@code null}
     * @param movement      the transactional call to run
     * @return the saved record
     */
    private TransactionRecord execute(String accountNumber, TransactionType type, BigDecimal amount,
                                      String counterparty, Supplier<TransactionRecord> movement) {
        try {
            TransactionRecord saved = movement.get();
            log.info("{} of {} on account {} done, reference {}", type, amount, accountNumber, saved.getReferenceId());
            return saved;
        } catch (BusinessRuleException ex) {
            failedTransactionRecorder.record(accountNumber, type, amount, counterparty, ex.getMessage());
            throw ex;
        }
    }
}
