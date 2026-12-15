package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;

/**
 * Account use cases: open an account and look one up.
 */
public interface AccountService {

    /**
     * Opens an account for an existing customer.
     *
     * @param request the validated request
     * @return the new account, with its account number
     * @throws com.mindfire.banking.exception.ResourceNotFoundException  if the customer does not exist
     * @throws com.mindfire.banking.exception.DuplicateResourceException if the customer already has an account
     * @throws com.mindfire.banking.exception.BusinessRuleException      if the opening balance is below the minimum
     */
    AccountResponse openAccount(OpenAccountRequest request);

    /**
     * Returns one account.
     *
     * @param accountNumber the account number
     * @return the account
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if no account has this number
     */
    AccountResponse getAccount(String accountNumber);
}
