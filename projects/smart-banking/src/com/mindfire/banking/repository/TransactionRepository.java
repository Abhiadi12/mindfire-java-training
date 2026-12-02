package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Transaction;
import java.util.List;

/**
 * Stores transactions. A transaction is never changed or deleted once saved.
 */
public interface TransactionRepository {

    /**
     * Saves a transaction.
     *
     * @param transaction the transaction to store
     * @return the stored transaction
     */
    Transaction save(Transaction transaction);

    /**
     * Returns every transaction of one account, in the order they were saved.
     *
     * @param accountId the internal account id, for example "ACC-1"
     * @return a read-only list; empty if the account has no transactions
     */
    List<Transaction> findByAccountId(String accountId);
}
