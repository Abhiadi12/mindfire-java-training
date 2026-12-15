package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link AccountRepository} built on {@link JdbcTemplate}.
 *
 * <p>
 * Enums are stored by name ({@code SAVINGS}) and read back with {@code valueOf}.
 */
@Repository
@RequiredArgsConstructor
public class JdbcAccountRepository implements AccountRepository {

    private static final String COLUMNS =
            "id, account_number, customer_id, bank_id, account_type, status, balance, created_at, updated_at";
    private static final String INSERT =
            "INSERT INTO account (customer_id, bank_id, account_type, status, balance) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_ACCOUNT_NUMBER =
            "UPDATE account SET account_number = ? WHERE id = ?";
    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM account WHERE id = ?";
    private static final String SELECT_BY_ACCOUNT_NUMBER =
            "SELECT " + COLUMNS + " FROM account WHERE account_number = ?";
    private static final String EXISTS_BY_CUSTOMER_ID =
            "SELECT EXISTS (SELECT 1 FROM account WHERE customer_id = ?)";
    private static final String SELECT_BY_ACCOUNT_NUMBER_FOR_UPDATE =
            SELECT_BY_ACCOUNT_NUMBER + " FOR UPDATE";
    private static final String UPDATE_BALANCE =
            "UPDATE account SET balance = ? WHERE id = ?";

    private static final RowMapper<Account> ROW_MAPPER = (rs, rowNum) -> Account.builder()
            .id(rs.getLong("id"))
            .accountNumber(rs.getString("account_number"))
            .customerId(rs.getLong("customer_id"))
            .bankId(rs.getLong("bank_id"))
            .accountType(AccountType.valueOf(rs.getString("account_type")))
            .status(AccountStatus.valueOf(rs.getString("status")))
            .balance(rs.getBigDecimal("balance"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    /**
     * Inserts a new account without an account number.
     *
     * @param account the account to insert
     * @return the id MySQL generated for the new row
     */
    @Override
    public Long insert(Account account) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, account.getCustomerId());
            statement.setLong(2, account.getBankId());
            statement.setString(3, account.getAccountType().name());
            statement.setString(4, account.getStatus().name());
            statement.setBigDecimal(5, account.getBalance());
            return statement;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    /**
     * Sets the account number of an account that was just inserted.
     *
     * @param id            the account id
     * @param accountNumber the account number to set
     */
    @Override
    public void assignAccountNumber(Long id, String accountNumber) {
        jdbcTemplate.update(UPDATE_ACCOUNT_NUMBER, accountNumber, id);
    }

    /**
     * Finds an account by its internal id.
     *
     * @param id the account id
     * @return the account, or empty if none has this id
     */
    @Override
    public Optional<Account> findById(Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, ROW_MAPPER, id).stream().findFirst();
    }

    /**
     * Finds an account by its public account number.
     *
     * @param accountNumber the account number
     * @return the account, or empty if none has this number
     */
    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return jdbcTemplate.query(SELECT_BY_ACCOUNT_NUMBER, ROW_MAPPER, accountNumber).stream().findFirst();
    }

    /**
     * Checks whether a customer already has an account.
     *
     * @param customerId the customer id
     * @return {@code true} if the customer has an account
     */
    @Override
    public boolean existsByCustomerId(Long customerId) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EXISTS_BY_CUSTOMER_ID, Boolean.class, customerId));
    }

    /**
     * Finds an account by number and locks its row with {@code FOR UPDATE}.
     *
     * @param accountNumber the account number
     * @return the locked account, or empty if none has this number
     */
    @Override
    public Optional<Account> findByAccountNumberForUpdate(String accountNumber) {
        return jdbcTemplate.query(SELECT_BY_ACCOUNT_NUMBER_FOR_UPDATE, ROW_MAPPER, accountNumber).stream().findFirst();
    }

    /**
     * Sets a new balance.
     *
     * @param id      the account id
     * @param balance the new balance
     */
    @Override
    public void updateBalance(Long id, BigDecimal balance) {
        jdbcTemplate.update(UPDATE_BALANCE, balance, id);
    }
}
