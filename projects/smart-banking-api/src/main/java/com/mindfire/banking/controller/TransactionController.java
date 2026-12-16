package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.AmountRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@Tag(name = "Transactions", description = "Deposit, withdraw and see the history of one account")
@RestController
@RequestMapping("/api/v1/accounts/{accountNumber}")
@RequiredArgsConstructor
public class TransactionController {

    private static final int MAX_PAGE_SIZE = 100;

    private final TransactionService transactionService;
    private final AccessChecker accessChecker;

    /**
     * Deposits money into an account.
     *
     * @param accountNumber the account number
     * @param request       the amount
     * @param jwt           the caller's token, filled in by Spring Security
     * @return 200 OK with the transaction
     */
    @Operation(summary = "Deposit money")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Deposit successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "The account number or amount is not valid",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No account with this number",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422",
                    description = "The account is closed",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @Parameter(description = "Bank code and 10 digits", example = "MFB0000000001")
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @Valid @RequestBody AmountRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkAccount(accountNumber, jwt);
        TransactionResponse transaction = transactionService.deposit(accountNumber, request.amount());
        return ResponseEntity.ok(ApiResponse.success("Deposit successful", transaction));
    }

    /**
     * Withdraws money from an account.
     *
     * @param accountNumber the account number
     * @param request       the amount
     * @param jwt           the caller's token, filled in by Spring Security
     * @return 200 OK with the transaction
     */
    @Operation(summary = "Withdraw money",
            description = "A SAVINGS account must keep at least 1000.00. A refused withdrawal is saved as FAILED.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Withdrawal successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "The account number or amount is not valid",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No account with this number",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422",
                    description = "The account is closed, or the balance would go below the minimum",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @Parameter(description = "Bank code and 10 digits", example = "MFB0000000001")
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @Valid @RequestBody AmountRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkAccount(accountNumber, jwt);
        TransactionResponse transaction = transactionService.withdraw(accountNumber, request.amount());
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", transaction));
    }

    /**
     * Returns the account's transaction history, newest first, one page at a time.
     *
     * @param accountNumber the account number
     * @param page          the page number, starting at 0
     * @param size          the number of transactions per page, 1 to 100
     * @param jwt           the caller's token, filled in by Spring Security
     * @return 200 OK with the page
     */
    @Operation(summary = "Get transaction history",
            description = "Newest first, including FAILED attempts. A page past the end returns an empty list.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "History page"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "The account number, page or size is not valid",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No account with this number",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> getHistory(
            @Parameter(description = "Bank code and 10 digits", example = "MFB0000000001")
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX, message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @Parameter(description = "Page number, starting at 0")
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or more")
            int page,
            @Parameter(description = "Transactions per page, 1 to " + MAX_PAGE_SIZE)
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = MAX_PAGE_SIZE, message = "Size must be at most " + MAX_PAGE_SIZE)
            int size,
            @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkAccount(accountNumber, jwt);
        PageResponse<TransactionResponse> history = transactionService.getHistory(accountNumber, page, size);
        return ResponseEntity.ok(ApiResponse.success(
                "%d transaction(s) found".formatted(history.totalElements()), history));
    }
}
