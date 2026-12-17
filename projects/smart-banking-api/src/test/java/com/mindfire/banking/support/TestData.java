package com.mindfire.banking.support;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.entity.Customer;
import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ready-made objects for tests, so each test only sets up what it really checks.
 */
public final class TestData {

    /** A valid account number. */
    public static final String ACCOUNT_NUMBER = "MFB0000000001";

    /** A second valid account number. */
    public static final String OTHER_ACCOUNT_NUMBER = "MFB0000000002";

    /** A fixed time, so results never depend on the clock. */
    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

    private TestData() {
    }

    /**
     * A saved customer.
     *
     * @param id the customer id
     * @return the customer
     */
    public static Customer customer(Long id) {
        return Customer.builder()
                .id(id)
                .fullName("Asha Rao")
                .email("asha@example.com")
                .phone("9876543210")
                .createdAt(CREATED_AT)
                .build();
    }

    /**
     * A saved ACTIVE account.
     *
     * @param id            the account id
     * @param accountNumber the account number
     * @param customerId    the owner's customer id
     * @param type          the account type
     * @param balance       the balance, for example {@code "5000.00"}
     * @return the account
     */
    public static Account account(Long id, String accountNumber, Long customerId, AccountType type, String balance) {
        return Account.builder()
                .id(id)
                .accountNumber(accountNumber)
                .customerId(customerId)
                .bankId(1L)
                .accountType(type)
                .status(AccountStatus.ACTIVE)
                .balance(new BigDecimal(balance))
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .build();
    }

    /**
     * A saved SUCCESS transaction record on account 1.
     *
     * @param id           the record id
     * @param type         the transaction type
     * @param amount       the amount
     * @param balanceAfter the balance after it
     * @return the record
     */
    public static TransactionRecord transactionRecord(Long id, TransactionType type, String amount,
                                                      String balanceAfter) {
        return TransactionRecord.builder()
                .id(id)
                .accountId(1L)
                .type(type)
                .status(TransactionStatus.SUCCESS)
                .amount(new BigDecimal(amount))
                .balanceAfter(new BigDecimal(balanceAfter))
                .referenceId("ref-" + id)
                .createdAt(CREATED_AT)
                .build();
    }

    /**
     * The seeded bank.
     *
     * @return the bank with code MFB
     */
    public static Bank bank() {
        return Bank.builder().id(1L).name("Mindfire Bank").code("MFB").createdAt(CREATED_AT).build();
    }

    /**
     * A customer's login.
     *
     * @param customerId the linked customer id
     * @return the login
     */
    public static AppUser customerUser(Long customerId) {
        return AppUser.builder()
                .id(2L)
                .username("asha@example.com")
                .passwordHash("$2a$10$hash")
                .role(Role.CUSTOMER)
                .customerId(customerId)
                .createdAt(CREATED_AT)
                .build();
    }

    /**
     * The admin login.
     *
     * @return the admin login, with no customer id
     */
    public static AppUser adminUser() {
        return AppUser.builder()
                .id(1L)
                .username("admin@mindfire.bank")
                .passwordHash("$2a$10$hash")
                .role(Role.ADMIN)
                .createdAt(CREATED_AT)
                .build();
    }
}
