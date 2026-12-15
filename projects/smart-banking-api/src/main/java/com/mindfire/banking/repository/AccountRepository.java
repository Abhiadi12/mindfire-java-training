package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Account;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Reads and writes accounts in the database.
 */
public interface AccountRepository {

    /**
     * Inserts a new account without an account number.
     *
     * @param account the account to insert
     * @return the id MySQL generated for the new row
     */
    Long insert(Account account);

    /**
     * Sets the account number of an account that was just inserted.
     *
     * @param id            the account id
     * @param accountNumber the account number to set
     */
    void assignAccountNumber(Long id, String accountNumber);

    /**
     * Finds an account by its internal id.
     *
     * @param id the account id
     * @return the account, or empty if none has this id
     */
    Optional<Account> findById(Long id);

    /**
     * Finds an account by its public account number.
     *
     * @param accountNumber the account number, for example {@code MFB0000000001}
     * @return the account, or empty if none has this number
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Checks whether a customer already has an account.
     *
     * @param customerId the customer id
     * @return {@code true} if the customer has an account
     */
    boolean existsByCustomerId(Long customerId);

    /**
     * Finds an account by number and locks its row until the current transaction ends.
     * Other transactions that want the same row wait. Must be called inside a transaction.
     *
     * @param accountNumber the account number
     * @return the locked account, or empty if none has this number
     */
    Optional<Account> findByAccountNumberForUpdate(String accountNumber);

    /**
     * Sets a new balance.
     *
     * @param id      the account id
     * @param balance the new balance
     */
    void updateBalance(Long id, BigDecimal balance);
}
