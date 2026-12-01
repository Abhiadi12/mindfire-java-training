package com.mindfire.banking.service;

import com.mindfire.banking.dto.AccountResponse;
import com.mindfire.banking.dto.CreateAccountRequest;

/**
 * Account use cases offered to the controller.
 * The controller depends on this interface, not on the class that implements
 * it.
 */
public interface AccountService {

    /**
     * Opens an account for an existing customer. Each customer can have only one
     * account.
     *
     * @param request customer id, account type and opening balance
     * @return the new account, including its account number
     * @throws com.mindfire.banking.exception.ResourceNotFoundException  if the
     *                                                                   customer
     *                                                                   does not
     *                                                                   exist
     * @throws com.mindfire.banking.exception.DuplicateResourceException if the
     *                                                                   customer
     *                                                                   already has
     *                                                                   an account
     * @throws com.mindfire.banking.exception.BadInputException          if the
     *                                                                   opening
     *                                                                   balance is
     *                                                                   not allowed
     */
    AccountResponse createAccount(CreateAccountRequest request);
}
