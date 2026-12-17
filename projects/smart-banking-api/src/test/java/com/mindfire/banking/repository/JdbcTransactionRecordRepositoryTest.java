package com.mindfire.banking.repository;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.TransactionStatus;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.support.JdbcMocks;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JdbcTransactionRecordRepository} with a mocked {@link JdbcTemplate}.
 */
@ExtendWith(MockitoExtension.class)
class JdbcTransactionRecordRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private JdbcTransactionRecordRepository repository;

    /**
     * insert binds all 8 values; a null counterparty is passed as SQL NULL.
     *
     * @throws SQLException never, the JDBC objects are mocks
     */
    @Test
    void insertBindsAllEightValues() throws SQLException {
        JdbcMocks.returnGeneratedKey(jdbcTemplate, 30L);
        TransactionRecord record = TestData.transactionRecord(null, TransactionType.WITHDRAWAL, "100.00", "4900.00");
        record.setFailureReason("Insufficient balance");

        assertThat(repository.insert(record)).isEqualTo(30L);

        PreparedStatement statement = JdbcMocks.capturedInsertStatement(jdbcTemplate);
        verify(statement).setLong(1, 1L);
        verify(statement).setString(2, "WITHDRAWAL");
        verify(statement).setString(3, "SUCCESS");
        verify(statement).setBigDecimal(4, new BigDecimal("100.00"));
        verify(statement).setBigDecimal(5, new BigDecimal("4900.00"));
        verify(statement).setString(6, "ref-null");
        verify(statement).setString(7, null);
        verify(statement).setString(8, "Insufficient balance");
    }

    /**
     * The page query gets the limit and offset, and the mapper reads every column.
     *
     * @throws SQLException never, the ResultSet is a mock
     */
    @Test
    void findByAccountIdPassesLimitAndOffsetAndMapsRows() throws SQLException {
        when(resultSet.getLong("id")).thenReturn(3L);
        when(resultSet.getLong("account_id")).thenReturn(1L);
        when(resultSet.getString("type")).thenReturn("TRANSFER_IN");
        when(resultSet.getString("status")).thenReturn("FAILED");
        when(resultSet.getBigDecimal("amount")).thenReturn(new BigDecimal("50.00"));
        when(resultSet.getBigDecimal("balance_after")).thenReturn(new BigDecimal("1050.00"));
        when(resultSet.getString("reference_id")).thenReturn("ref-3");
        when(resultSet.getString("counterparty_account_number")).thenReturn(TestData.OTHER_ACCOUNT_NUMBER);
        when(resultSet.getString("failure_reason")).thenReturn(null);
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(jdbcTemplate.query(contains("LIMIT ? OFFSET ?"), ArgumentMatchers.<RowMapper<TransactionRecord>>any(),
                eq(1L), eq(10), eq(20L)))
                .thenAnswer(invocation -> List.of(
                        invocation.<RowMapper<TransactionRecord>>getArgument(1).mapRow(resultSet, 0)));

        List<TransactionRecord> page = repository.findByAccountId(1L, 10, 20L);

        assertThat(page).singleElement().satisfies(row -> {
            assertThat(row.getType()).isEqualTo(TransactionType.TRANSFER_IN);
            assertThat(row.getStatus()).isEqualTo(TransactionStatus.FAILED);
            assertThat(row.getCounterpartyAccountNumber()).isEqualTo(TestData.OTHER_ACCOUNT_NUMBER);
        });
    }

    /**
     * The count query result is returned, and null becomes 0.
     */
    @Test
    void countHandlesNull() {
        when(jdbcTemplate.queryForObject(contains("COUNT(*)"), eq(Long.class), eq(1L))).thenReturn(21L);
        when(jdbcTemplate.queryForObject(contains("COUNT(*)"), eq(Long.class), eq(2L))).thenReturn(null);

        assertThat(repository.countByAccountId(1L)).isEqualTo(21L);
        assertThat(repository.countByAccountId(2L)).isZero();
    }

    /**
     * findById returns the row when it exists.
     */
    @Test
    void findByIdReturnsRow() {
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<TransactionRecord>>any(),
                eq(3L))).thenReturn(List.of(TestData.transactionRecord(3L, TransactionType.DEPOSIT, "1.00", "1.00")));

        assertThat(repository.findById(3L)).isPresent();
    }
}
