package com.mindfire.banking.dto.response;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account data sent back to the client. The internal database id is left out.
 *
 * @param accountNumber the public account number, for example {@code MFB0000000001}
 * @param customerId    the owner's customer id
 * @param accountType   the kind of account
 * @param status        whether the account is active or closed
 * @param balance       the current balance
 * @param createdAt     when the account was opened
 */
public record AccountResponse(String accountNumber, Long customerId, AccountType accountType,
                              AccountStatus status, BigDecimal balance, LocalDateTime createdAt) {

    /**
     * Copies the fields of an entity into a response.
     *
     * @param account the entity
     * @return the response
     */
    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getAccountNumber(), account.getCustomerId(),
                account.getAccountType(), account.getStatus(), account.getBalance(), account.getCreatedAt());
    }
}
