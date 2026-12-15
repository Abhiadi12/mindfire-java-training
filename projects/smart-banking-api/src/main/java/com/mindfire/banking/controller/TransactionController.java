package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.AmountRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_REGEX;

/**
 * REST endpoints that move money on one account and show its history, under
 * {@code /api/v1/accounts/{accountNumber}}.
 */
@RestController
@RequestMapping("/api/v1/accounts/{accountNumber}")
@RequiredArgsConstructor
public class TransactionController {

    private static final int MAX_PAGE_SIZE = 100;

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

    /**
     * Returns the account's transaction history, newest first, one page at a time.
     *
     * @param accountNumber the account number
     * @param page          the page number, starting at 0
     * @param size          the number of transactions per page, 1 to 100
     * @return 200 OK with the page
     */
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> getHistory(
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or more")
            int page,
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = MAX_PAGE_SIZE, message = "Size must be at most " + MAX_PAGE_SIZE)
            int size) {
        PageResponse<TransactionResponse> history = transactionService.getHistory(accountNumber, page, size);
        return ResponseEntity.ok(ApiResponse.success(
                "%d transaction(s) found".formatted(history.totalElements()), history));
    }
}
