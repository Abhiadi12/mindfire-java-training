package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.TransferRequest;
import com.mindfire.banking.dto.response.PageResponse;
import com.mindfire.banking.dto.response.TransactionResponse;
import com.mindfire.banking.dto.response.TransferResponse;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.TransactionService;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.WebTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static com.mindfire.banking.support.TestJwts.asAdmin;
import static com.mindfire.banking.support.TestJwts.asCustomer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link TransactionController} and {@link TransferController}. Both use
 * the same service, so one test class loads both controllers.
 */
@WebMvcTest({TransactionController.class, TransferController.class})
@Import(WebTestConfig.class)
class TransactionControllerTest {

    private static final String AMOUNT_BODY = "{\"amount\":500.00}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @MockitoBean
    private AccessChecker accessChecker;

    /**
     * The admin may deposit into any account.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminDeposits() throws Exception {
        when(transactionService.deposit(TestData.ACCOUNT_NUMBER, new BigDecimal("500.00")))
                .thenReturn(response(TransactionType.DEPOSIT, "5500.00"));

        mockMvc.perform(post("/api/v1/accounts/{n}/deposit", TestData.ACCOUNT_NUMBER).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(AMOUNT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Deposit successful"))
                .andExpect(jsonPath("$.data.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.data.failureReason").doesNotExist());
    }

    /**
     * A customer withdraws from their own account.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerWithdraws() throws Exception {
        when(transactionService.withdraw(TestData.ACCOUNT_NUMBER, new BigDecimal("500.00")))
                .thenReturn(response(TransactionType.WITHDRAWAL, "4500.00"));

        mockMvc.perform(post("/api/v1/accounts/{n}/withdraw", TestData.ACCOUNT_NUMBER).with(asCustomer(1L))
                        .contentType(MediaType.APPLICATION_JSON).content(AMOUNT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.balanceAfter").value(4500.00));

        verify(accessChecker).checkAccount(eq(TestData.ACCOUNT_NUMBER), any(Jwt.class));
    }

    /**
     * The admin may not withdraw: only the owner takes money out.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminCannotWithdraw() throws Exception {
        mockMvc.perform(post("/api/v1/accounts/{n}/withdraw", TestData.ACCOUNT_NUMBER).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(AMOUNT_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(transactionService);
    }

    /**
     * A zero amount fails validation.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void zeroAmountIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/accounts/{n}/deposit", TestData.ACCOUNT_NUMBER).with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("amount"));
    }

    /**
     * Without page and size, the defaults 0 and 20 are used.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void historyUsesDefaultPaging() throws Exception {
        when(transactionService.getHistory(TestData.ACCOUNT_NUMBER, 0, 20))
                .thenReturn(PageResponse.of(List.of(response(TransactionType.DEPOSIT, "5000.00")), 0, 20, 1));

        mockMvc.perform(get("/api/v1/accounts/{n}/transactions", TestData.ACCOUNT_NUMBER).with(asCustomer(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("1 transaction(s) found"))
                .andExpect(jsonPath("$.data.totalPages").value(1));
    }

    /**
     * Page below 0 and size above 100 both fail, and both are reported.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void historyRejectsBadPaging() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/{n}/transactions", TestData.ACCOUNT_NUMBER).with(asAdmin())
                        .param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));

        verifyNoInteractions(transactionService);
    }

    /**
     * A customer transfers from their own account; the ownership check uses the sender.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerTransfers() throws Exception {
        TransactionRecord out = TestData.transactionRecord(3L, TransactionType.TRANSFER_OUT, "500.00", "4500.00");
        out.setCounterpartyAccountNumber(TestData.OTHER_ACCOUNT_NUMBER);
        when(transactionService.transfer(any(TransferRequest.class)))
                .thenReturn(TransferResponse.from(out, TestData.ACCOUNT_NUMBER));

        mockMvc.perform(post("/api/v1/transfers").with(asCustomer(1L)).contentType(MediaType.APPLICATION_JSON)
                        .content(transferBody(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.toAccountNumber").value(TestData.OTHER_ACCOUNT_NUMBER));

        verify(accessChecker).checkAccount(eq(TestData.ACCOUNT_NUMBER), any(Jwt.class));
    }

    /**
     * A transfer to the same account is 400 BAD_INPUT.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void sameAccountTransferIsBadInput() throws Exception {
        when(transactionService.transfer(any())).thenThrow(new BadInputException("Cannot transfer to the same account"));

        mockMvc.perform(post("/api/v1/transfers").with(asCustomer(1L)).contentType(MediaType.APPLICATION_JSON)
                        .content(transferBody(TestData.ACCOUNT_NUMBER, TestData.ACCOUNT_NUMBER)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_INPUT"));
    }

    /**
     * The admin may not transfer.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminCannotTransfer() throws Exception {
        mockMvc.perform(post("/api/v1/transfers").with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content(transferBody(TestData.ACCOUNT_NUMBER, TestData.OTHER_ACCOUNT_NUMBER)))
                .andExpect(status().isForbidden());
    }

    /**
     * A transaction DTO for account ...01.
     *
     * @param type         the type
     * @param balanceAfter the balance after
     * @return the DTO
     */
    private static TransactionResponse response(TransactionType type, String balanceAfter) {
        return TransactionResponse.from(TestData.transactionRecord(1L, type, "500.00", balanceAfter),
                TestData.ACCOUNT_NUMBER);
    }

    /**
     * A transfer body of 500.00.
     *
     * @param from sender account number
     * @param to   receiver account number
     * @return the JSON
     */
    private static String transferBody(String from, String to) {
        return """
                {"fromAccountNumber":"%s","toAccountNumber":"%s","amount":500.00}
                """.formatted(from, to);
    }
}
