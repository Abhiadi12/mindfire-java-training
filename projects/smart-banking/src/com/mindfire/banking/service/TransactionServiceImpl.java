package com.mindfire.banking.service;

import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;
import com.mindfire.banking.dto.WithdrawRequest;
import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.Transaction;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.InsufficientFundsException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRepository;
import com.mindfire.banking.util.IdGenerator;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Moves money and records every movement as a Transaction.
 *
 * <p>
 * The account changes its own balance (credit / debit); this class finds the account,
 * asks it to change, and saves both the account and the transaction.
 */
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IdGenerator transactionIdGenerator;

    /**
     * @param accountRepository      used to find and save accounts
     * @param transactionRepository  where transactions are stored
     * @param transactionIdGenerator gives transaction ids (TXN-1, TXN-2, ...)
     */
    public TransactionServiceImpl(AccountRepository accountRepository,
                                  TransactionRepository transactionRepository,
                                  IdGenerator transactionIdGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionIdGenerator = transactionIdGenerator;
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
