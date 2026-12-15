package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.dto.response.TransferResponse;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.function.Supplier;

/**
 * Default {@link TransactionService}.
 *
 * <p>
 * This class is deliberately NOT {@code @Transactional}. It calls {@link TransactionExecutor},
 * whose transaction is fully finished (committed or rolled back) when the call returns. Only
 * then, if a banking rule refused the movement, it asks {@link FailedTransactionRecorder} to
 * save a FAILED record.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionExecutor transactionExecutor;
    private final FailedTransactionRecorder failedTransactionRecorder;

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
