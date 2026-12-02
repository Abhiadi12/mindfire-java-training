package com.mindfire.banking.service;

import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;
import com.mindfire.banking.dto.TransferRequest;
import com.mindfire.banking.dto.TransferResponse;
import com.mindfire.banking.dto.WithdrawRequest;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Transaction;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.AccountClosedException;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.InsufficientFundsException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRepository;
import com.mindfire.banking.util.IdGenerator;
import com.mindfire.banking.util.MoneyUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Moves money and records every movement as a Transaction.
 *
 * <p>
 * The account changes its own balance (credit / debit); this class finds the
 * account,
 * asks it to change, and saves both the account and the transaction.
 */
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IdGenerator transactionIdGenerator;
    private final IdGenerator transferIdGenerator;

    /**
     * @param accountRepository      used to find and save accounts
     * @param transactionRepository  where transactions are stored
     * @param transactionIdGenerator gives transaction ids (TXN-1, TXN-2, ...)
     * @param transferIdGenerator    gives transfer reference ids (TRF-1, TRF-2,
     *                               ...)
     */
    public TransactionServiceImpl(AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            IdGenerator transactionIdGenerator,
            IdGenerator transferIdGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionIdGenerator = transactionIdGenerator;
        this.transferIdGenerator = transferIdGenerator;
    }

    @Override
    public TransactionResponse deposit(DepositRequest request) {
        Account account = findAccount(request.accountNumber());

        BigDecimal newBalance = account.credit(request.amount());

        Transaction transaction = Transaction.success(
                transactionIdGenerator.nextId(),
                account.getId(),
                TransactionType.DEPOSIT,
                request.amount(),
                newBalance,
                null,
                null,
                LocalDateTime.now());

        accountRepository.save(account);
        transactionRepository.save(transaction);
        return TransactionResponse.from(transaction, account.getAccountNumber());
    }

    @Override
    public TransactionResponse withdraw(WithdrawRequest request) {
        Account account = findAccount(request.accountNumber());

        BigDecimal newBalance;
        try {
            newBalance = account.debit(request.amount());
        } catch (InsufficientFundsException e) {
            transactionRepository.save(Transaction.failed(
                    transactionIdGenerator.nextId(),
                    account.getId(),
                    TransactionType.WITHDRAWAL,
                    request.amount(),
                    account.getBalance(),
                    null,
                    null,
                    e.getMessage(),
                    LocalDateTime.now()));
            throw e;
        }

        Transaction transaction = Transaction.success(
                transactionIdGenerator.nextId(),
                account.getId(),
                TransactionType.WITHDRAWAL,
                request.amount(),
                newBalance,
                null,
                null,
                LocalDateTime.now());

        accountRepository.save(account);
        transactionRepository.save(transaction);
        return TransactionResponse.from(transaction, account.getAccountNumber());
    }

    @Override
    public TransferResponse transfer(TransferRequest request) {
        Account from = findAccount(request.fromAccountNumber());
        Account to = findAccount(request.toAccountNumber());

        if (from.equals(to)) {
            throw new BadInputException("Cannot transfer to the same account");
        }
        if (!to.getStatus().allowsTransactions()) {
            throw new AccountClosedException(to.getAccountNumber());
        }
        MoneyUtils.requirePositive(request.amount(), "amount");

        String referenceId = transferIdGenerator.nextId();
        LocalDateTime now = LocalDateTime.now();

        BigDecimal fromBalance;
        try {
            fromBalance = from.debit(request.amount());
        } catch (InsufficientFundsException e) {
            transactionRepository.save(Transaction.failed(
                    transactionIdGenerator.nextId(),
                    from.getId(),
                    TransactionType.TRANSFER_OUT,
                    request.amount(),
                    from.getBalance(),
                    referenceId,
                    to.getAccountNumber(),
                    e.getMessage(),
                    now));
            throw e;
        }
        BigDecimal toBalance = to.credit(request.amount());

        Transaction out = Transaction.success(transactionIdGenerator.nextId(), from.getId(),
                TransactionType.TRANSFER_OUT, request.amount(), fromBalance,
                referenceId, to.getAccountNumber(), now);
        Transaction in = Transaction.success(transactionIdGenerator.nextId(), to.getId(),
                TransactionType.TRANSFER_IN, request.amount(), toBalance,
                referenceId, from.getAccountNumber(), now);

        accountRepository.save(from);
        accountRepository.save(to);
        transactionRepository.save(out);
        transactionRepository.save(in);

        return new TransferResponse(referenceId, from.getAccountNumber(), to.getAccountNumber(),
                out.getAmount(), fromBalance);
    }

    @Override
    public List<TransactionResponse> getHistory(String accountNumber) {
        Account account = findAccount(accountNumber);

        return transactionRepository.findByAccountId(account.getId()).stream()
                .sorted((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                .map(transaction -> TransactionResponse.from(transaction, account.getAccountNumber()))
                .toList();
    }

    /**
     * Finds an account by its number (case does not matter).
     *
     * @throws BadInputException         if the number is empty
     * @throws ResourceNotFoundException if no account has this number
     */
    private Account findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new BadInputException("Account number is required");
        }
        String number = accountNumber.strip().toUpperCase();
        return accountRepository.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Account", number));
    }
}
