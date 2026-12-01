package com.mindfire.banking.entity;

import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.exception.AccountClosedException;
import com.mindfire.banking.exception.BadInputException;
import com.mindfire.banking.exception.InsufficientFundsException;
import com.mindfire.banking.util.MoneyUtils;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A bank account: the only place where a balance lives and the only class that
 * may change it.
 *
 * <p>
 * Relationships are stored as ids: {@code customerId} links to the owning
 * Customer
 * (1 — 1 for now) and {@code bankId} links to the Bank (1 — N). Account does
 * not hold
 * its transactions; the transaction repository finds them by account id.
 *
 * <p>
 * There is no {@code setBalance}. Money moves only through
 * {@link #credit(BigDecimal)} and
 * {@link #debit(BigDecimal)}, which enforce the account's status and its type's
 * minimum balance.
 * Two accounts are equal when their ids match.
 */
public final class Account {

    private final String id;
    private final String accountNumber;
    private final String customerId;
    private final String bankId;
    private final AccountType type;
    private final LocalDateTime openedAt;
    private final AccountStatus status;
    private BigDecimal balance;

    /**
     * Opens an ACTIVE account.
     *
     * @param id             unique id, for example "ACC-1"
     * @param accountNumber  number the customer uses, for example "MFB0000000001"
     * @param customerId     id of the owning customer
     * @param bankId         id of the bank holding the account
     * @param type           account type, which decides the minimum balance
     * @param openingBalance first deposit; must be at least the type's minimum
     *                       balance
     * @param openedAt       when the account was opened
     * @throws IllegalArgumentException if a required value is missing
     * @throws BadInputException        if the opening balance is negative, has more
     *                                  than
     *                                  2 decimals or is below the type's minimum
     */
    public Account(String id, String accountNumber, String customerId, String bankId,
            AccountType type, BigDecimal openingBalance, LocalDateTime openedAt) {
        this.id = requireText(id, "id");
        this.accountNumber = requireText(accountNumber, "account number");
        this.customerId = requireText(customerId, "customer id");
        this.bankId = requireText(bankId, "bank id");
        this.type = Objects.requireNonNull(type, "account type must not be null");
        this.openedAt = Objects.requireNonNull(openedAt, "openedAt must not be null");

        this.balance = checkOpeningBalance(type, openingBalance);
        this.status = AccountStatus.ACTIVE;
    }

    /**
     * Checks an opening balance for the given account type. The constructor uses
     * it, and the
     * service can call it first, so no id or account number is used up by a refused
     * request.
     *
     * @param type           the account type
     * @param openingBalance the amount to check
     * @return the amount with 2 decimal places
     * @throws BadInputException if the amount is negative, has more than 2 decimals
     *                           or is below the minimum
     */
    public static BigDecimal checkOpeningBalance(AccountType type, BigDecimal openingBalance) {
        BigDecimal opening = MoneyUtils.requireNonNegative(openingBalance, "opening balance");
        if (opening.compareTo(type.getMinimumBalance()) < 0) {
            throw new BadInputException("Opening balance for " + type.getDisplayName()
                    + " must be at least " + type.getMinimumBalance());
        }
        return opening;
    }

    /**
     * Adds money to the account.
     *
     * @param amount amount to add, greater than zero with at most 2 decimals
     * @return the balance after the credit
     * @throws AccountClosedException if the account status does not allow
     *                                transactions
     * @throws BadInputException      if the amount is not a valid positive amount
     */
    public BigDecimal credit(BigDecimal amount) {
        requireTransactionsAllowed();
        BigDecimal value = MoneyUtils.requirePositive(amount, "amount");
        balance = balance.add(value);
        return balance;
    }

    /**
     * Takes money out of the account. The balance may not drop below the type's
     * minimum.
     *
     * @param amount amount to take out, greater than zero with at most 2 decimals
     * @return the balance after the debit
     * @throws AccountClosedException     if the status does not allow transactions
     * @throws BadInputException          if the amount is not a valid positive
     *                                    amount
     * @throws InsufficientFundsException if the balance would drop below the
     *                                    minimum
     */
    public BigDecimal debit(BigDecimal amount) {
        requireTransactionsAllowed();
        BigDecimal value = MoneyUtils.requirePositive(amount, "amount");
        BigDecimal newBalance = balance.subtract(value);
        if (newBalance.compareTo(type.getMinimumBalance()) < 0) {
            throw new InsufficientFundsException(balance, value, type.getMinimumBalance());
        }
        balance = newBalance;
        return balance;
    }

    public String getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getBankId() {
        return bankId;
    }

    public AccountType getType() {
        return type;
    }

    public AccountStatus getStatus() {
        return status;
    }

    /**
     * @return the current balance; BigDecimal is immutable, so callers cannot
     *         change it
     */
    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    /**
     * Two Account objects represent the same account when their ids are equal.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Account other))
            return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Account{number=" + accountNumber + ", type=" + type + ", status=" + status
                + ", balance=" + balance + "}";
    }

    /**
     * Stops any money movement unless the current status allows it.
     *
     * @throws AccountClosedException if the status does not allow transactions
     */
    private void requireTransactionsAllowed() {
        if (!status.allowsTransactions()) {
            throw new AccountClosedException(accountNumber);
        }
    }

    /**
     * Guards the entity against a broken state.
     *
     * @param value the text to check
     * @param field field name used in the error message
     * @return the value without leading or trailing spaces
     * @throws IllegalArgumentException if the value is null or blank
     */
    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Account " + field + " must not be blank");
        }
        return value.strip();
    }
}
