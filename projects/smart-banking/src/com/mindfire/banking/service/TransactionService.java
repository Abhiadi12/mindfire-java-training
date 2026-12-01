package com.mindfire.banking.service;

import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;
import com.mindfire.banking.dto.WithdrawRequest;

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

    /**
     * Takes money out of an account and records a WITHDRAWAL transaction.
     * If there is not enough money, a FAILED transaction is recorded and the error is thrown.
     *
     * @param request account number and amount
     * @return the recorded transaction, including the new balance
     * @throws com.mindfire.banking.exception.BadInputException           if the account number or amount is invalid
     * @throws com.mindfire.banking.exception.ResourceNotFoundException   if the account does not exist
     * @throws com.mindfire.banking.exception.AccountClosedException      if the account is closed
     * @throws com.mindfire.banking.exception.InsufficientFundsException if the balance would drop below the minimum
     */
    TransactionResponse withdraw(WithdrawRequest request);
}
