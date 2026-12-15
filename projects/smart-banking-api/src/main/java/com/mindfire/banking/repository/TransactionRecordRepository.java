package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;

/**
 * Writes transaction records to the database.
 */
public interface TransactionRecordRepository {

    /**
     * Inserts a transaction record.
     *
     * @param transactionRecord the record to insert, without an id
     * @return the id MySQL generated for the new row
     */
    Long insert(TransactionRecord transactionRecord);
}
