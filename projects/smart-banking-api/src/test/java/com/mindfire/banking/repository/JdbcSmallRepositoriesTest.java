package com.mindfire.banking.repository;

import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.entity.Bank;
import com.mindfire.banking.enums.Role;
import com.mindfire.banking.support.JdbcMocks;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the smaller repositories: app users, revoked tokens and banks.
 */
@ExtendWith(MockitoExtension.class)
class JdbcSmallRepositoriesTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    /**
     * An admin has no customer id, so column 4 is set to SQL NULL with setNull.
     *
     * @throws SQLException never, the JDBC objects are mocks
     */
    @Test
    void appUserSaveBindsNullCustomerIdForAdmin() throws SQLException {
        JdbcMocks.returnGeneratedKey(jdbcTemplate, 1L);
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<AppUser>>any(), eq(1L)))
                .thenReturn(List.of(TestData.adminUser()));

        new JdbcAppUserRepository(jdbcTemplate).save(TestData.adminUser());

        PreparedStatement statement = JdbcMocks.capturedInsertStatement(jdbcTemplate);
        verify(statement).setString(3, "ADMIN");
        verify(statement).setNull(4, Types.BIGINT);
    }

    /**
     * A customer's login stores the customer id.
     *
     * @throws SQLException never, the JDBC objects are mocks
     */
    @Test
    void appUserSaveBindsCustomerId() throws SQLException {
        JdbcMocks.returnGeneratedKey(jdbcTemplate, 2L);
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<AppUser>>any(), eq(2L)))
                .thenReturn(List.of(TestData.customerUser(5L)));

        new JdbcAppUserRepository(jdbcTemplate).save(TestData.customerUser(5L));

        verify(JdbcMocks.capturedInsertStatement(jdbcTemplate)).setLong(4, 5L);
    }

    /**
     * The app user mapper reads a NULL customer_id as null, not 0.
     *
     * @throws SQLException never, the ResultSet is a mock
     */
    @Test
    void appUserMapperKeepsNullCustomerId() throws SQLException {
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("username")).thenReturn("admin@mindfire.bank");
        when(resultSet.getString("password_hash")).thenReturn("$2a$10$hash");
        when(resultSet.getString("role")).thenReturn("ADMIN");
        when(resultSet.getObject("customer_id", Long.class)).thenReturn(null);
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(jdbcTemplate.query(contains("WHERE username = ?"), ArgumentMatchers.<RowMapper<AppUser>>any(),
                eq("admin@mindfire.bank")))
                .thenAnswer(invocation -> List.of(invocation.<RowMapper<AppUser>>getArgument(1).mapRow(resultSet, 0)));

        AppUser user = new JdbcAppUserRepository(jdbcTemplate).findByUsername("admin@mindfire.bank").orElseThrow();

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.getCustomerId()).isNull();
    }

    /**
     * existsByUsername returns the EXISTS result.
     */
    @Test
    void appUserExistsByUsername() {
        when(jdbcTemplate.queryForObject(contains("username = ?"), eq(Boolean.class), eq("a@b.co"))).thenReturn(true);

        assertThat(new JdbcAppUserRepository(jdbcTemplate).existsByUsername("a@b.co")).isTrue();
    }

    /**
     * Revoked tokens: save converts Instant to Timestamp, and delete returns the row count.
     */
    @Test
    void revokedTokenRepositoryConvertsInstants() {
        Instant expiry = Instant.parse("2026-12-01T10:30:00Z");
        JdbcRevokedTokenRepository repository = new JdbcRevokedTokenRepository(jdbcTemplate);

        repository.save("jti-1", expiry);
        verify(jdbcTemplate).update(contains("INSERT IGNORE"), eq("jti-1"), eq(Timestamp.from(expiry)));

        when(jdbcTemplate.update(contains("DELETE"), eq(Timestamp.from(expiry)))).thenReturn(3);
        when(jdbcTemplate.queryForObject(contains("jti = ?"), eq(Boolean.class), eq("jti-1"))).thenReturn(false);
        assertThat(repository.deleteExpiredBefore(expiry)).isEqualTo(3);
        assertThat(repository.existsByJti("jti-1")).isFalse();
    }

    /**
     * The bank mapper reads every column.
     *
     * @throws SQLException never, the ResultSet is a mock
     */
    @Test
    void bankFindByCodeMapsTheRow() throws SQLException {
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("name")).thenReturn("Mindfire Bank");
        when(resultSet.getString("code")).thenReturn("MFB");
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(jdbcTemplate.query(contains("WHERE code = ?"), ArgumentMatchers.<RowMapper<Bank>>any(), eq("MFB")))
                .thenAnswer(invocation -> List.of(invocation.<RowMapper<Bank>>getArgument(1).mapRow(resultSet, 0)));

        assertThat(new JdbcBankRepository(jdbcTemplate).findByCode("MFB"))
                .hasValueSatisfying(bank -> assertThat(bank.getName()).isEqualTo("Mindfire Bank"));
    }
}
