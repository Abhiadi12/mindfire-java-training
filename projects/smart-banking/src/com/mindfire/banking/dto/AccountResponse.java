package com.mindfire.banking.dto;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import java.math.BigDecimal;

/**
 * Account details sent back to the controller. The Account entity itself never
 * leaves the service.
 *
 * @param accountNumber number shown to the customer, for example
 *                      "MFB0000000001"
 * @param customerId    owner of the account
 * @param type          SAVINGS or CURRENT
 * @param status        ACTIVE or CLOSED
 * @param balance       current balance
 */
public record AccountResponse(String accountNumber, String customerId, AccountType type,
        AccountStatus status, BigDecimal balance) {

    /**
     * Copies the fields the controller needs from an Account.
     *
     * @param account the entity
     * @return the response
     */
    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getAccountNumber(), account.getCustomerId(),
                account.getType(), account.getStatus(), account.getBalance());
    }
}
