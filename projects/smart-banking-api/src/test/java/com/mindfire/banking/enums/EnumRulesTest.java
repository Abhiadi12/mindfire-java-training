package com.mindfire.banking.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the business rules stored on the enums.
 */
class EnumRulesTest {

    /**
     * Each account type has the right minimum balance.
     *
     * @param type            the account type
     * @param expectedMinimum the minimum it must have
     */
    @ParameterizedTest(name = "{0} keeps at least {1}")
    @CsvSource({"SAVINGS, 1000.00", "CURRENT, 0.00"})
    void accountTypeHasMinimumBalance(AccountType type, BigDecimal expectedMinimum) {
        assertThat(type.getMinimumBalance()).isEqualByComparingTo(expectedMinimum);
    }

    /**
     * Only an ACTIVE account allows deposits, withdrawals and transfers.
     */
    @Test
    void onlyActiveAccountAllowsTransactions() {
        assertThat(AccountStatus.ACTIVE.allowsTransactions()).isTrue();
        assertThat(AccountStatus.CLOSED.allowsTransactions()).isFalse();
    }

    /**
     * Deposits and incoming transfers add money.
     *
     * @param type a credit type
     */
    @ParameterizedTest
    @EnumSource(value = TransactionType.class, names = {"DEPOSIT", "TRANSFER_IN"})
    void creditTypesAddMoney(TransactionType type) {
        assertThat(type.isCredit()).isTrue();
    }

    /**
     * Withdrawals and outgoing transfers take money out.
     *
     * @param type a debit type
     */
    @ParameterizedTest
    @EnumSource(value = TransactionType.class, names = {"WITHDRAWAL", "TRANSFER_OUT"})
    void debitTypesTakeMoney(TransactionType type) {
        assertThat(type.isCredit()).isFalse();
    }
}
