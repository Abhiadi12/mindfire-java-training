package com.mindfire.banking.service;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Moves money inside one database transaction per call.
 *
 * <p>
 * Each method locks the account rows first, so two requests on the same account run one
 * after the other. If a rule is broken it throws, and Spring rolls back everything this
 * call did.
 */
@Component
@RequiredArgsConstructor
public class TransactionExecutor {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    /**
     * Adds money to an active account.
     *
     * @param accountNumber the account number
     * @param amount        the amount to add
     * @return the saved transaction record
     */
    @Transactional
    public TransactionRecord deposit(String accountNumber, BigDecimal amount) {
        Account account = lockActiveAccount(accountNumber);
        BigDecimal newBalance = account.getBalance().add(amount);
        accountRepository.updateBalance(account.getId(), newBalance);
        Long id = insertSuccess(account, TransactionType.DEPOSIT, amount, newBalance, newReferenceId(), null);
        return transactionRecordRepository.findById(id).orElseThrow();
    }

    /**
     * Takes money from an active account if the balance stays at or above the minimum for
     * its account type.
     *
     * @param accountNumber the account number
     * @param amount        the amount to take
     * @return the saved transaction record
     */
    @Transactional
    public TransactionRecord withdraw(String accountNumber, BigDecimal amount) {
        Account account = lockActiveAccount(accountNumber);
        BigDecimal newBalance = balanceAfterDebit(account, amount);
        accountRepository.updateBalance(account.getId(), newBalance);
        Long id = insertSuccess(account, TransactionType.WITHDRAWAL, amount, newBalance, newReferenceId(), null);
        return transactionRecordRepository.findById(id).orElseThrow();
    }

    /**
     * Moves money from one active account to another.
     *
     * <p>
     * Both rows are locked in account-number order, whichever way the money goes. If two
     * transfers A to B and B to A run at the same moment, both try to lock A first, so one
     * simply waits for the other instead of each holding one lock and waiting forever for
     * the other (a deadlock).
     *
     * <p>
     * Both balances and both records (TRANSFER_OUT and TRANSFER_IN, sharing one reference)
     * are saved together, or nothing is saved.
     *
     * @param fromAccountNumber the sender's account number
     * @param toAccountNumber   the receiver's account number, different from the sender's
     * @param amount            the amount to move
     * @return the sender's TRANSFER_OUT record
     */
    @Transactional
    public TransactionRecord transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        boolean senderFirst = fromAccountNumber.compareTo(toAccountNumber) < 0;
        Account firstLocked = lockActiveAccount(senderFirst ? fromAccountNumber : toAccountNumber);
        Account secondLocked = lockActiveAccount(senderFirst ? toAccountNumber : fromAccountNumber);
        Account sender = senderFirst ? firstLocked : secondLocked;
        Account receiver = senderFirst ? secondLocked : firstLocked;

        BigDecimal senderBalance = balanceAfterDebit(sender, amount);
        BigDecimal receiverBalance = receiver.getBalance().add(amount);
        accountRepository.updateBalance(sender.getId(), senderBalance);
        accountRepository.updateBalance(receiver.getId(), receiverBalance);

        String referenceId = newReferenceId();
        Long outId = insertSuccess(sender, TransactionType.TRANSFER_OUT, amount, senderBalance,
                referenceId, receiver.getAccountNumber());
        insertSuccess(receiver, TransactionType.TRANSFER_IN, amount, receiverBalance,
                referenceId, sender.getAccountNumber());
        return transactionRecordRepository.findById(outId).orElseThrow();
    }

    /**
     * Loads and locks the account, and checks that money may move on it.
     *
     * @param accountNumber the account number
     * @return the locked account
     */
    private Account lockActiveAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "number", accountNumber));
        if (!account.getStatus().allowsTransactions()) {
            throw new BusinessRuleException("Account %s is %s".formatted(accountNumber, account.getStatus()));
        }
        return account;
    }

    /**
     * Works out the balance after taking money out, and refuses if it would drop below the
     * minimum for the account type.
     *
     * @param account the account money leaves
     * @param amount  the amount to take
     * @return the new balance
     */
    private BigDecimal balanceAfterDebit(Account account, BigDecimal amount) {
        BigDecimal newBalance = account.getBalance().subtract(amount);
        BigDecimal minimumBalance = account.getAccountType().getMinimumBalance();
        if (newBalance.compareTo(minimumBalance) < 0) {
            throw new BusinessRuleException("Insufficient balance: a %s must keep at least %s"
                    .formatted(account.getAccountType().getDisplayName(), minimumBalance));
        }
        return newBalance;
    }

    /**
     * Saves a successful transaction record.
     *
     * @param account      the account
     * @param type         the kind of movement
     * @param amount       the amount moved
     * @param balanceAfter the new balance
     * @param referenceId  the receipt number
     * @param counterparty the other account of a transfer, or {@code null}
     * @return the id of the saved record
     */
    private Long insertSuccess(Account account, TransactionType type, BigDecimal amount, BigDecimal balanceAfter,
                               String referenceId, String counterparty) {
        return transactionRecordRepository.insert(TransactionRecord.builder()
                .accountId(account.getId())
                .type(type)
                .status(TransactionStatus.SUCCESS)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .referenceId(referenceId)
                .counterpartyAccountNumber(counterparty)
                .build());
    }

    /**
     * Creates a new receipt number.
     *
     * @return a random UUID as text
     */
    private String newReferenceId() {
        return UUID.randomUUID().toString();
    }
}
