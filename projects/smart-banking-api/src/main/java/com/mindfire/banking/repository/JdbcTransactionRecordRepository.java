package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Objects;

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
}
