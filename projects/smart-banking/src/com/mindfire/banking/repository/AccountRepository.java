package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Account;
import java.util.Optional;

/**
 * Stores accounts and finds them again.
 * It says what can be done, not how; the in-memory class decides how.
 */
public interface AccountRepository {

    /**
     * Saves a new account or replaces an existing one with the same id.
     *
     * @param account the account to store
     * @return the stored account
     */
    Account save(Account account);

    /**
     * Checks if the customer already owns an account. Used for the
     * one-account-per-customer rule.
     *
     * @param customerId the customer to check
     * @return true if the customer already has an account
     */
    boolean existsByCustomerId(String customerId);

    /**
     * Finds an account by the number shown to the customer.
     *
     * @param accountNumber for example "MFB0000000001"
     * @return the account, or empty if no account has this number
     */
    Optional<Account> findByAccountNumber(String accountNumber);
}
