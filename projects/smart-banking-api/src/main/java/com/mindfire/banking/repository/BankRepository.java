package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Bank;

import java.util.Optional;

/**
 * Reads banks from the database.
 */
public interface BankRepository {

    /**
     * Finds a bank by its code.
     *
     * @param code the bank code, for example {@code MFB}
     * @return the bank, or empty if no bank has this code
     */
    Optional<Bank> findByCode(String code);
}
