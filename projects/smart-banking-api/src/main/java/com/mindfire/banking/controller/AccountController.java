package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_MESSAGE;
import static com.mindfire.banking.util.ValidationPatterns.ACCOUNT_NUMBER_REGEX;

/**
 * REST endpoints for accounts under {@code /api/v1/accounts}.
 *
 * <p>
 * Accounts are found by account number, never by the internal database id.
 */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * Opens an account for a customer.
     *
     * @param request the customer id, account type and opening balance
     * @return 201 Created, with a {@code Location} header pointing to the new account
     */
    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        AccountResponse account = accountService.openAccount(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}")
                .buildAndExpand(account.accountNumber())
                .toUri();
        return ResponseEntity.created(location).body(ApiResponse.success("Account opened", account));
    }

    /**
     * Returns one account.
     *
     * @param accountNumber the account number, for example {@code MFB0000000001}
     * @return 200 OK with the account
     */
    @GetMapping("/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccount(
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX,
                    message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber) {
        return ResponseEntity.ok(ApiResponse.success("Account found", accountService.getAccount(accountNumber)));
    }
}
