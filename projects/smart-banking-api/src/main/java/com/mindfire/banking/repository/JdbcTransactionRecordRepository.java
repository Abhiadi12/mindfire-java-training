package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link TransactionRecordRepository} built on {@link JdbcTemplate}.
 */
@Repository
@RequiredArgsConstructor
public class JdbcTransactionRecordRepository implements TransactionRecordRepository {

    private static final String INSERT = """
            INSERT INTO transaction_record
                (account_id, type, status, amount, balance_after, reference_id,
                 counterparty_account_number, failure_reason)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String COLUMNS = """
            id, account_id, type, status, amount, balance_after, reference_id,
            counterparty_account_number, failure_reason, created_at
            """;
    private static final String SELECT_BY_ID =
            "SELECT " + COLUMNS + " FROM transaction_record WHERE id = ?";
    private static final String SELECT_PAGE_BY_ACCOUNT_ID =
            "SELECT " + COLUMNS + """
             FROM transaction_record
            WHERE account_id = ?
            ORDER BY created_at DESC, id DESC
            LIMIT ? OFFSET ?
            """;
    private static final String COUNT_BY_ACCOUNT_ID =
            "SELECT COUNT(*) FROM transaction_record WHERE account_id = ?";

    private static final RowMapper<TransactionRecord> ROW_MAPPER = (rs, rowNum) -> TransactionRecord.builder()
            .id(rs.getLong("id"))
            .accountId(rs.getLong("account_id"))
            .type(TransactionType.valueOf(rs.getString("type")))
            .status(TransactionStatus.valueOf(rs.getString("status")))
            .amount(rs.getBigDecimal("amount"))
            .balanceAfter(rs.getBigDecimal("balance_after"))
            .referenceId(rs.getString("reference_id"))
            .counterpartyAccountNumber(rs.getString("counterparty_account_number"))
            .failureReason(rs.getString("failure_reason"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    /**
     * Inserts a transaction record. Optional fields may be {@code null}.
     *
     * @param transactionRecord the record to insert, without an id
     * @return the id MySQL generated for the new row
     */
    @Override
    public Long insert(TransactionRecord transactionRecord) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, transactionRecord.getAccountId());
            statement.setString(2, transactionRecord.getType().name());
            statement.setString(3, transactionRecord.getStatus().name());
            statement.setBigDecimal(4, transactionRecord.getAmount());
            statement.setBigDecimal(5, transactionRecord.getBalanceAfter());
            statement.setString(6, transactionRecord.getReferenceId());
            statement.setString(7, transactionRecord.getCounterpartyAccountNumber());
            statement.setString(8, transactionRecord.getFailureReason());
            return statement;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    /**
     * Finds a transaction record by id.
     *
     * @param id the record id
     * @return the record, or empty if none has this id
     */
    @Override
    public Optional<TransactionRecord> findById(Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, ROW_MAPPER, id).stream().findFirst();
    }

    /**
     * Returns one page of an account's records, newest first. Records created in the same
     * second are ordered by id, so the order is always the same. The sort matches the
     * {@code (account_id, created_at)} index, so MySQL reads rows in order instead of sorting.
     *
     * @param accountId the account id
     * @param limit     the maximum number of records to return
     * @param offset    how many of the newest records to skip
     * @return the records, or an empty list
     */
    @Override
    public List<TransactionRecord> findByAccountId(Long accountId, int limit, long offset) {
        return jdbcTemplate.query(SELECT_PAGE_BY_ACCOUNT_ID, ROW_MAPPER, accountId, limit, offset);
    }

    /**
     * Counts all records of an account.
     *
     * @param accountId the account id
     * @return the number of records
     */
    @Override
    public long countByAccountId(Long accountId) {
        Long count = jdbcTemplate.queryForObject(COUNT_BY_ACCOUNT_ID, Long.class, accountId);
        return count == null ? 0 : count;
    }
}
