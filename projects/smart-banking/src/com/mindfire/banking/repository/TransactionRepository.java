package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Transaction;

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
}
