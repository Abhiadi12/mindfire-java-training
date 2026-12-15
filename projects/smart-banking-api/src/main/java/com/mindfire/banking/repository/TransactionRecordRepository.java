package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;

import java.util.Optional;

/**
 * Reads and writes transaction records in the database.
 */
public interface TransactionRecordRepository {

    /**
     * Inserts a transaction record.
     *
     * @param transactionRecord the record to insert, without an id
     * @return the id MySQL generated for the new row
     */
    Long insert(TransactionRecord transactionRecord);

    /**
     * Finds a transaction record by id.
     *
     * @param id the record id
     * @return the record, or empty if none has this id
     */
    Optional<TransactionRecord> findById(Long id);
}
