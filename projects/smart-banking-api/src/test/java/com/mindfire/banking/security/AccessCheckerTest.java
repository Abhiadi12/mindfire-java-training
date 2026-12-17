package com.mindfire.banking.security;

import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.exception.ForbiddenException;
import com.mindfire.banking.repository.AccountRepository;
import com.mindfire.banking.support.TestData;
import com.mindfire.banking.support.TestJwts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AccessChecker}, the "is this yours?" rule.
 */
@ExtendWith(MockitoExtension.class)
class AccessCheckerTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccessChecker accessChecker;

    /**
     * The admin may see any customer, and the database is not even asked.
     */
    @Test
    void adminPassesEveryCheck() {
        assertThatCode(() -> accessChecker.checkCustomer(42L, TestJwts.adminJwt())).doesNotThrowAnyException();
        assertThatCode(() -> accessChecker.checkAccount(TestData.ACCOUNT_NUMBER, TestJwts.adminJwt()))
                .doesNotThrowAnyException();

        verifyNoInteractions(accountRepository);
    }

    /**
     * A customer may see their own details.
     */
    @Test
    void customerSeesOwnDetails() {
        assertThatCode(() -> accessChecker.checkCustomer(5L, TestJwts.customerJwt(5L))).doesNotThrowAnyException();
    }

    /**
     * A customer may not see another customer.
     */
    @Test
    void customerCannotSeeOtherCustomer() {
        assertThatThrownBy(() -> accessChecker.checkCustomer(6L, TestJwts.customerJwt(5L)))
                .isInstanceOf(ForbiddenException.class);
    }

    /**
     * A customer may use an account they own.
     */
    @Test
    void customerUsesOwnAccount() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 5L, AccountType.SAVINGS, "5000.00")));

        assertThatCode(() -> accessChecker.checkAccount(TestData.ACCOUNT_NUMBER, TestJwts.customerJwt(5L)))
                .doesNotThrowAnyException();
    }

    /**
     * A customer may not use someone else's account.
     */
    @Test
    void customerCannotUseOtherAccount() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.of(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 6L, AccountType.SAVINGS, "5000.00")));

        assertThatThrownBy(() -> accessChecker.checkAccount(TestData.ACCOUNT_NUMBER, TestJwts.customerJwt(5L)))
                .isInstanceOf(ForbiddenException.class);
    }

    /**
     * An unknown account is a 403 for a customer, not a 404, so they cannot probe which
     * account numbers exist.
     */
    @Test
    void unknownAccountIsForbiddenForCustomer() {
        when(accountRepository.findByAccountNumber(TestData.ACCOUNT_NUMBER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accessChecker.checkAccount(TestData.ACCOUNT_NUMBER, TestJwts.customerJwt(5L)))
                .isInstanceOf(ForbiddenException.class);
    }
}
