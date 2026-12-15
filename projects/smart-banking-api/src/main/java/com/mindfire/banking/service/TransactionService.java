package com.mindfire.banking.service;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.dto.response.TransferResponse;

import java.math.BigDecimal;

/**
 * Money movement use cases (deposit, withdraw, transfer) and transaction history.
 */
public interface TransactionService {

    /**
     * Adds money to an account.
     *
     * @param accountNumber the account number
     * @param amount        the amount to add
     * @return the transaction
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if the account does not exist
     * @throws com.mindfire.banking.exception.BusinessRuleException     if the account is closed
     */
    TransactionResponse deposit(String accountNumber, BigDecimal amount);

    /**
     * Takes money from an account.
     *
     * @param accountNumber the account number
     * @param amount        the amount to take
     * @return the transaction
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if the account does not exist
     * @throws com.mindfire.banking.exception.BusinessRuleException     if the account is closed or the
     *                                                                  balance would drop below the minimum
     */
    TransactionResponse withdraw(String accountNumber, BigDecimal amount);

    /**
     * Moves money from one account to another.
     *
     * @param request the validated transfer request
     * @return the transfer, as seen by the sender
     * @throws com.mindfire.banking.exception.BadInputException         if both accounts are the same
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if either account does not exist
     * @throws com.mindfire.banking.exception.BusinessRuleException     if either account is closed or the
     *                                                                  sender's balance would drop below the minimum
     */
    TransferResponse transfer(TransferRequest request);

    /**
     * Returns one page of an account's transaction history, newest first. FAILED attempts
     * are included.
     *
     * @param accountNumber the account number
     * @param page          the page number, starting at 0
     * @param size          the number of transactions per page
     * @return the page
     * @throws com.mindfire.banking.exception.ResourceNotFoundException if the account does not exist
     */
    PageResponse<TransactionResponse> getHistory(String accountNumber, int page, int size);
}
