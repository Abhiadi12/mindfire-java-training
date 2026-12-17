package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Customer;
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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link JdbcCustomerRepository} with a mocked {@link JdbcTemplate}.
 * They check the values bound to the {@code ?} placeholders and how a row becomes a
 * {@link Customer}. Whether the SQL itself is correct needs a real database, which is an
 * integration test.
 */
@ExtendWith(MockitoExtension.class)
class JdbcCustomerRepositoryTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private JdbcCustomerRepository repository;

    /**
     * save binds name, email and phone in order, reads the generated id, and loads the row back.
     *
     * @throws SQLException never, the JDBC objects are mocks
     */
    @Test
    void saveBindsValuesAndReadsRowBack() throws SQLException {
        JdbcMocks.returnGeneratedKey(jdbcTemplate, 1L);
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<Customer>>any(), eq(1L)))
                .thenReturn(List.of(TestData.customer(1L)));

        Customer saved = repository.save(Customer.builder()
                .fullName("Asha Rao").email("asha@example.com").phone("9876543210").build());

        assertThat(saved.getId()).isEqualTo(1L);
        PreparedStatement statement = JdbcMocks.capturedInsertStatement(jdbcTemplate);
        verify(statement).setString(1, "Asha Rao");
        verify(statement).setString(2, "asha@example.com");
        verify(statement).setString(3, "9876543210");
    }

    /**
     * The row mapper copies each column into the right field. The stub runs the repository's
     * own mapper on a fake row, just as JdbcTemplate does for each real row.
     *
     * @throws SQLException never, the ResultSet is a mock
     */
    @Test
    void findByIdMapsTheRow() throws SQLException {
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("full_name")).thenReturn("Asha Rao");
        when(resultSet.getString("email")).thenReturn("asha@example.com");
        when(resultSet.getString("phone")).thenReturn("9876543210");
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(TestData.CREATED_AT));
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<Customer>>any(), eq(1L)))
                .thenAnswer(invocation -> {
                    RowMapper<Customer> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(resultSet, 0));
                });

        Optional<Customer> found = repository.findById(1L);

        assertThat(found).hasValueSatisfying(customer -> {
            assertThat(customer.getFullName()).isEqualTo("Asha Rao");
            assertThat(customer.getEmail()).isEqualTo("asha@example.com");
            assertThat(customer.getCreatedAt()).isEqualTo(TestData.CREATED_AT);
        });
    }

    /**
     * No row means an empty Optional, not null and not an exception.
     */
    @Test
    void findByIdReturnsEmptyWhenNoRow() {
        when(jdbcTemplate.query(contains("WHERE id = ?"), ArgumentMatchers.<RowMapper<Customer>>any(), eq(9L)))
                .thenReturn(List.of());

        assertThat(repository.findById(9L)).isEmpty();
    }

    /**
     * findAll returns every row the query gives.
     */
    @Test
    void findAllReturnsAllRows() {
        when(jdbcTemplate.query(contains("ORDER BY id DESC"), ArgumentMatchers.<RowMapper<Customer>>any()))
                .thenReturn(List.of(TestData.customer(2L), TestData.customer(1L)));

        assertThat(repository.findAll()).hasSize(2);
    }

    /**
     * The EXISTS queries turn MySQL's answer into a boolean, and treat null as false.
     */
    @Test
    void existsQueriesReturnBooleans() {
        when(jdbcTemplate.queryForObject(contains("email = ?"), eq(Boolean.class), eq("asha@example.com")))
                .thenReturn(true);
        when(jdbcTemplate.queryForObject(contains("phone = ?"), eq(Boolean.class), eq("9876543210")))
                .thenReturn(null);

        assertThat(repository.existsByEmail("asha@example.com")).isTrue();
        assertThat(repository.existsByPhone("9876543210")).isFalse();
    }
}
