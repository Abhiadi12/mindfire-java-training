package com.mindfire.banking.repository;

import com.mindfire.banking.entity.AppUser;
import com.mindfire.banking.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.Objects;
import java.util.Optional;

/**
 * {@link AppUserRepository} built on {@link JdbcTemplate} and plain SQL.
 */
@Repository
@RequiredArgsConstructor
public class JdbcAppUserRepository implements AppUserRepository {

    private static final String INSERT =
            "INSERT INTO app_user (username, password_hash, role, customer_id) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_USERNAME =
            "SELECT id, username, password_hash, role, customer_id, created_at FROM app_user WHERE username = ?";
    private static final String SELECT_BY_ID =
            "SELECT id, username, password_hash, role, customer_id, created_at FROM app_user WHERE id = ?";
    private static final String EXISTS_BY_USERNAME =
            "SELECT EXISTS (SELECT 1 FROM app_user WHERE username = ?)";

    private static final RowMapper<AppUser> ROW_MAPPER = (rs, rowNum) -> AppUser.builder()
            .id(rs.getLong("id"))
            .username(rs.getString("username"))
            .passwordHash(rs.getString("password_hash"))
            .role(Role.valueOf(rs.getString("role")))
            .customerId(rs.getObject("customer_id", Long.class))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    /**
     * Inserts the row and loads it back with its generated id and creation time.
     *
     * @param appUser the login to insert, without an id
     * @return the saved login
     */
    @Override
    public AppUser save(AppUser appUser) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, appUser.getUsername());
            statement.setString(2, appUser.getPasswordHash());
            statement.setString(3, appUser.getRole().name());
            if (appUser.getCustomerId() == null) {
                statement.setNull(4, Types.BIGINT);
            } else {
                statement.setLong(4, appUser.getCustomerId());
            }
            return statement;
        }, keyHolder);
        Long id = Objects.requireNonNull(keyHolder.getKey()).longValue();
        return jdbcTemplate.query(SELECT_BY_ID, ROW_MAPPER, id).stream().findFirst().orElseThrow();
    }

    /**
     * Finds a login by username.
     *
     * @param username the username, in lowercase
     * @return the login, or empty if none has this username
     */
    @Override
    public Optional<AppUser> findByUsername(String username) {
        return jdbcTemplate.query(SELECT_BY_USERNAME, ROW_MAPPER, username).stream().findFirst();
    }

    /**
     * Checks whether a username is already used.
     *
     * @param username the username, in lowercase
     * @return {@code true} if a login has this username
     */
    @Override
    public boolean existsByUsername(String username) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EXISTS_BY_USERNAME, Boolean.class, username));
    }
}
