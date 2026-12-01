package com.mindfire.banking.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Creates account numbers: the bank code followed by a 10-digit running number,
 * for example MFB0000000001, MFB0000000002.
 */
public class AccountNumberGenerator {

    private final String bankCode;
    private final AtomicLong counter = new AtomicLong();

    /**
     * @param bankCode short bank code put in front of every number, for example "MFB"
     */
    public AccountNumberGenerator(String bankCode) {
        this.bankCode = bankCode;
    }

    /**
     * Returns the next account number. %010d pads the number with zeros to 10 digits.
     *
     * @return a new account number, for example "MFB0000000001"
     */
    public String nextAccountNumber() {
        return bankCode + String.format("%010d", counter.incrementAndGet());
    }
}
