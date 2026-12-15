package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.ApiResponse;
import com.mindfire.banking.dto.response.TransferResponse;
import com.mindfire.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransactionService transactionService;

    /**
     * Transfers money between two accounts.
     *
     * @param request the sender, receiver and amount
     * @return 200 OK with the transfer
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Transfer successful", transactionService.transfer(request)));
    }
}
