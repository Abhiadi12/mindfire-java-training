package com.mindfire.banking.support;

import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Helpers for repository tests that use a mocked {@link JdbcTemplate}.
 */
public final class JdbcMocks {

    private JdbcMocks() {
    }

    /**
     * Makes the next insert act as if MySQL generated this id. Like the real MySQL driver,
     * the key is a {@link BigInteger}.
     *
     * @param jdbcTemplate the mocked template
     * @param id           the id MySQL "creates"
     */
    public static void returnGeneratedKey(JdbcTemplate jdbcTemplate, long id) {
        doAnswer(invocation -> {
            KeyHolder keyHolder = invocation.getArgument(1);
            keyHolder.getKeyList().add(Map.of("GENERATED_KEY", BigInteger.valueOf(id)));
            return 1;
        }).when(jdbcTemplate).update(any(PreparedStatementCreator.class), any(KeyHolder.class));
    }

    /**
     * Runs the statement-building lambda the repository passed to {@code update}, on a mocked
     * connection, and returns the statement so the test can check which values were set.
     *
     * @param jdbcTemplate the mocked template, after the insert ran
     * @return the mocked statement the lambda filled in
     * @throws SQLException never, the JDBC objects are mocks
     */
    public static PreparedStatement capturedInsertStatement(JdbcTemplate jdbcTemplate) throws SQLException {
        ArgumentCaptor<PreparedStatementCreator> creatorCaptor = ArgumentCaptor.forClass(PreparedStatementCreator.class);
        verify(jdbcTemplate).update(creatorCaptor.capture(), any(KeyHolder.class));

        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(statement);

        creatorCaptor.getValue().createPreparedStatement(connection);
        return statement;
    }
}
