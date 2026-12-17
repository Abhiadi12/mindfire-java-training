package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Account;
import com.mindfire.banking.enums.AccountStatus;
import com.mindfire.banking.enums.AccountType;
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
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JdbcAccountRepository} with a mocked {@link JdbcTemplate}.
 */
@ExtendWith(MockitoExtension.class)
class JdbcAccountRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private JdbcAccountRepository repository;

    /**
     * insert stores enums by name and returns the generated id as a Long.
     *
     * @throws SQLException never, the JDBC objects are mocks
     */
    @Test
    void insertBindsEnumNamesAndReturnsId() throws SQLException {
        JdbcMocks.returnGeneratedKey(jdbcTemplate, 7L);

        Long id = repository.insert(TestData.account(null, null, 1L, AccountType.SAVINGS, "5000.00"));

        assertThat(id).isEqualTo(7L);
        PreparedStatement statement = JdbcMocks.capturedInsertStatement(jdbcTemplate);
        verify(statement).setLong(1, 1L);
        verify(statement).setString(3, "SAVINGS");
        verify(statement).setString(4, "ACTIVE");
        verify(statement).setBigDecimal(5, new BigDecimal("5000.00"));
    }

    /**
     * The row mapper reads enums back with valueOf.
     *
     * @throws SQLException never, the ResultSet is a mock
     */
    @Test
    void findByAccountNumberMapsTheRow() throws SQLException {
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("account_number")).thenReturn(TestData.ACCOUNT_NUMBER);
        when(resultSet.getLong("customer_id")).thenReturn(5L);
        when(resultSet.getLong("bank_id")).thenReturn(1L);
        when(resultSet.getString("account_type")).thenReturn("CURRENT");
        when(resultSet.getString("status")).thenReturn("CLOSED");
        when(resultSet.getBigDecimal("balance")).thenReturn(new BigDecimal("12.50"));
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(resultSet.getTimestamp("updated_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(jdbcTemplate.query(endsWith("account_number = ?"), ArgumentMatchers.<RowMapper<Account>>any(),
                eq(TestData.ACCOUNT_NUMBER)))
                .thenAnswer(invocation -> List.of(invocation.<RowMapper<Account>>getArgument(1).mapRow(resultSet, 0)));

        Account account = repository.findByAccountNumber(TestData.ACCOUNT_NUMBER).orElseThrow();

        assertThat(account.getAccountType()).isEqualTo(AccountType.CURRENT);
        assertThat(account.getStatus()).isEqualTo(AccountStatus.CLOSED);
        assertThat(account.getCustomerId()).isEqualTo(5L);
    }

    /**
     * The locking lookup really uses SELECT ... FOR UPDATE.
     */
    @Test
    void lockingLookupUsesForUpdate() {
        when(jdbcTemplate.query(endsWith("FOR UPDATE"), ArgumentMatchers.<RowMapper<Account>>any(),
                eq(TestData.ACCOUNT_NUMBER))).thenReturn(List.of());

        assertThat(repository.findByAccountNumberForUpdate(TestData.ACCOUNT_NUMBER)).isEmpty();
    }

    /**
     * The update methods pass their values in the order of the placeholders.
     */
    @Test
    void updatesBindValuesInOrder() {
        repository.assignAccountNumber(7L, "MFB0000000007");
        repository.updateBalance(7L, new BigDecimal("10.00"));

        verify(jdbcTemplate).update(contains("SET account_number = ?"), eq("MFB0000000007"), eq(7L));
        verify(jdbcTemplate).update(contains("SET balance = ?"), eq(new BigDecimal("10.00")), eq(7L));
    }

    /**
     * findById and existsByCustomerId pass the id through.
     */
    @Test
    void findByIdAndExistsUseTheId() {
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<Account>>any(), eq(7L)))
                .thenReturn(List.of(TestData.account(7L, "MFB0000000007", 1L, AccountType.SAVINGS, "1.00")));
        when(jdbcTemplate.queryForObject(contains("customer_id = ?"), eq(Boolean.class), eq(1L))).thenReturn(true);

        assertThat(repository.findById(7L)).isPresent();
        assertThat(repository.existsByCustomerId(1L)).isTrue();
    }
}
