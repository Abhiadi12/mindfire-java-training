package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Transaction;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Keeps transactions in a Map while the app runs, in the order they happened.
 * Data is lost when the app stops.
 */
public class InMemoryTransactionRepository implements TransactionRepository {

    private final Map<String, Transaction> transactions = new LinkedHashMap<>();

    @Override
    public Transaction save(Transaction transaction) {
        transactions.put(transaction.getId(), transaction);
        return transaction;
    }
}
