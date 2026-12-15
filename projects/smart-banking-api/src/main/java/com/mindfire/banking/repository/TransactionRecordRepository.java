package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;

import java.util.List;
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

    /**
     * Returns one page of an account's records, newest first.
     *
     * @param accountId the account id
     * @param limit     the maximum number of records to return
     * @param offset    how many of the newest records to skip
     * @return the records, or an empty list
     */
    List<TransactionRecord> findByAccountId(Long accountId, int limit, long offset);

    /**
     * Counts all records of an account.
     *
     * @param accountId the account id
     * @return the number of records
     */
    long countByAccountId(Long accountId);
}
