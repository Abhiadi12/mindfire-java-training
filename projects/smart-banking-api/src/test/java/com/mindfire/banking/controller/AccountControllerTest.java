package com.mindfire.banking.controller;

import com.mindfire.banking.dto.request.OpenAccountRequest;
import com.mindfire.banking.dto.response.AccountResponse;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.exception.BusinessRuleException;
import com.mindfire.banking.exception.ResourceNotFoundException;
import com.mindfire.banking.security.AccessChecker;
import com.mindfire.banking.service.AccountService;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.WebTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static com.mindfire.banking.support.TestJwts.asAdmin;
import static com.mindfire.banking.support.TestJwts.asCustomer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link AccountController}.
 */
@WebMvcTest(AccountController.class)
@Import(WebTestConfig.class)
class AccountControllerTest {

    private static final String OPEN_BODY = """
            {"customerId":1,"accountType":"SAVINGS","openingBalance":5000.00}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private AccessChecker accessChecker;

    /**
     * Opening an account: 201 with the account number in Location; "SAVINGS" became the enum.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void adminOpensAccount() throws Exception {
        when(accountService.openAccount(new OpenAccountRequest(1L, AccountType.SAVINGS, new BigDecimal("5000.00"))))
                .thenReturn(AccountResponse.from(
                        TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));

        mockMvc.perform(post("/api/v1/accounts").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(OPEN_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/accounts/" + TestData.ACCOUNT_NUMBER))
                .andExpect(jsonPath("$.data.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.data.balance").value(5000.00));
    }

    /**
     * An unknown account type cannot become the enum: 400.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unknownAccountTypeIsMalformed() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").with(asAdmin()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":1,"accountType":"GOLD","openingBalance":5000.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_REQUEST"));

        verifyNoInteractions(accountService);
    }

    /**
     * A broken bank rule is 422.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void belowMinimumIsUnprocessable() throws Exception {
        when(accountService.openAccount(any())).thenThrow(new BusinessRuleException("Opening balance too low"));

        mockMvc.perform(post("/api/v1/accounts").with(asAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(OPEN_BODY))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("BUSINESS_RULE_VIOLATION"));
    }

    /**
     * Only the admin opens accounts.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerCannotOpenAccount() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").with(asCustomer(1L))
                        .contentType(MediaType.APPLICATION_JSON).content(OPEN_BODY))
                .andExpect(status().isForbidden());
    }

    /**
     * A customer reads their account after the ownership check.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void customerReadsOwnAccount() throws Exception {
        when(accountService.getAccount(TestData.ACCOUNT_NUMBER)).thenReturn(AccountResponse.from(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 1L, AccountType.SAVINGS, "5000.00")));

        mockMvc.perform(get("/api/v1/accounts/{number}", TestData.ACCOUNT_NUMBER).with(asCustomer(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountNumber").value(TestData.ACCOUNT_NUMBER));

        verify(accessChecker).checkAccount(any(), any());
    }

    /**
     * A malformed account number is refused before any lookup.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void malformedAccountNumberIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/abc").with(asAdmin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("accountNumber"));

        verifyNoInteractions(accountService, accessChecker);
    }

    /**
     * An unknown account is 404 for the admin.
     *
     * @throws Exception if MockMvc fails
     */
    @Test
    void unknownAccountIsNotFound() throws Exception {
        when(accountService.getAccount(TestData.ACCOUNT_NUMBER))
                .thenThrow(new ResourceNotFoundException("Account", "number", TestData.ACCOUNT_NUMBER));

        mockMvc.perform(get("/api/v1/accounts/{number}", TestData.ACCOUNT_NUMBER).with(asAdmin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }
}
