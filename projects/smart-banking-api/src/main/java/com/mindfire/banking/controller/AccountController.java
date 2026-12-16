package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@Tag(name = "Accounts", description = "Open and look up accounts")
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccessChecker accessChecker;

    /**
     * Opens an account for a customer.
     *
     * @param request the customer id, account type and opening balance
     * @return 201 Created, with a {@code Location} header pointing to the new account
     */
    @Operation(summary = "Open an account",
            description = "One account per customer. A SAVINGS account needs at least 1000.00 to open, "
                    + "a CURRENT account can open with 0.00.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Account opened"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "A field is missing or not valid",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No customer with this id",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "The customer already has an account",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422",
                    description = "The opening balance is below the minimum for the account type",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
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
     * @param jwt           the caller's token, filled in by Spring Security
     * @return 200 OK with the account
     */
    @Operation(summary = "Get an account by account number")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Account found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "The account number is not in the right format",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "No account with this number",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping("/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccount(
            @Parameter(description = "Bank code and 10 digits", example = "MFB0000000001")
            @PathVariable @Pattern(regexp = ACCOUNT_NUMBER_REGEX,
                    message = ACCOUNT_NUMBER_MESSAGE)
            String accountNumber,
            @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkAccount(accountNumber, jwt);
        return ResponseEntity.ok(ApiResponse.success("Account found", accountService.getAccount(accountNumber)));
    }
}
