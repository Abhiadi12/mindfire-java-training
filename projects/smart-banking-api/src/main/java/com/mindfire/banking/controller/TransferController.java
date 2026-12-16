package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.TransferResponse;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for moving money between two accounts, under {@code /api/v1/transfers}.
 *
 * <p>
 * A transfer touches two accounts, so it has its own URL instead of sitting under one account.
 */
@Tag(name = "Transfers", description = "Move money between two accounts")
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransactionService transactionService;
    private final AccessChecker accessChecker;

    /**
     * Transfers money between two accounts.
     *
     * @param request the sender, receiver and amount
     * @param jwt     the caller's token, filled in by Spring Security
     * @return 200 OK with the transfer
     */
    @Operation(summary = "Transfer money",
            description = "Both accounts change together or not at all. The sender gets a TRANSFER_OUT "
                    + "record and the receiver a TRANSFER_IN record with the same reference id. "
                    + "A refused transfer is saved as FAILED in the sender's history.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Transfer successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "A field is not valid, or both account numbers are the same",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "One of the accounts does not exist",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422",
                    description = "An account is closed, or the sender would go below the minimum balance",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest request,
                                                                 @AuthenticationPrincipal Jwt jwt) {
        accessChecker.checkAccount(request.fromAccountNumber(), jwt);
        return ResponseEntity.ok(ApiResponse.success("Transfer successful", transactionService.transfer(request)));
    }
}
