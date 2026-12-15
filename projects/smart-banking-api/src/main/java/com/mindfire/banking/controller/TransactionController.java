package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.AmountRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_REGEX;

/**
 * REST endpoints that move money on one account, under
 * {@code /api/v1/accounts/{accountNumber}}.
 */
@RestController
@RequestMapping("/api/v1/accounts/{accountNumber}")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Deposits money into an account.
     *
     * @param accountNumber the account number
     * @param request       the amount
     * @return 200 OK with the transaction
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @Valid @RequestBody AmountRequest request) {
        TransactionResponse transaction = transactionService.deposit(accountNumber, request.amount());
        return ResponseEntity.ok(ApiResponse.success("Deposit successful", transaction));
    }

    /**
     * Withdraws money from an account.
     *
     * @param accountNumber the account number
     * @param request       the amount
     * @return 200 OK with the transaction
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @Valid @RequestBody AmountRequest request) {
        TransactionResponse transaction = transactionService.withdraw(accountNumber, request.amount());
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", transaction));
    }
}
