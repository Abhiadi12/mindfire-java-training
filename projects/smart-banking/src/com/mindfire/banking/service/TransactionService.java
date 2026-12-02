package com.mindfire.banking.service;

import com.mindfire.banking.dto.DepositRequest;
import com.mindfire.banking.dto.TransactionResponse;
import com.mindfire.banking.dto.TransferRequest;
import com.mindfire.banking.dto.TransferResponse;
import com.mindfire.banking.dto.WithdrawRequest;
import java.util.List;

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

    /**
     * Moves money from one account to another. Records TRANSFER_OUT on the sender and
     * TRANSFER_IN on the receiver, both with the same reference id.
     * If the sender does not have enough money, a FAILED TRANSFER_OUT is recorded and nothing moves.
     *
     * @param request sender, receiver and amount
     * @return the transfer reference and the sender's new balance
     * @throws com.mindfire.banking.exception.BadInputException           if input is invalid or both accounts are the same
     * @throws com.mindfire.banking.exception.ResourceNotFoundException   if either account does not exist
     * @throws com.mindfire.banking.exception.AccountClosedException      if either account is closed
     * @throws com.mindfire.banking.exception.InsufficientFundsException if the sender would drop below the minimum
     */
    TransferResponse transfer(TransferRequest request);

    /**
     * Returns every transaction of an account, oldest first, including FAILED attempts.
     *
     * @param accountNumber for example "MFB0000000001" (case does not matter)
     * @return the transactions; empty if there are none
     * @throws com.mindfire.banking.exception.BadInputException         if the account number is empty
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if the account does not exist
     */
    List<TransactionResponse> getHistory(String accountNumber);
}
