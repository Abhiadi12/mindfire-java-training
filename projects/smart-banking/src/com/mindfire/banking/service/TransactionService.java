package com.mindfire.banking.service;

import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;

/**
 * Money movement use cases offered to the controller.
 * The controller depends on this interface, not on the class that implements it.
 */
public interface TransactionService {

    /**
     * Puts money into an account and records a DEPOSIT transaction.
     *
     * @param request account number and amount
     * @return the recorded transaction, including the new balance
     * @throws com.mindfire.banking.exception.BadInputException         if the account number or amount is invalid
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if the account does not exist
     * @throws com.mindfire.banking.exception.AccountClosedException    if the account is closed
     */
    TransactionResponse deposit(DepositRequest request);
}
