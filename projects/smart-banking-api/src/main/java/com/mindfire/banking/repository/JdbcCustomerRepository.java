package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Customer;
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
 * {@link CustomerRepository} built on {@link JdbcTemplate} and plain SQL.
 *
 * <p>
 * Every query uses {@code ?} placeholders, so input values are never joined into the SQL
 * text. This prevents SQL injection.
 */
@Repository
@RequiredArgsConstructor
public class JdbcCustomerRepository implements CustomerRepository {

    private static final String INSERT =
            "INSERT INTO customer (full_name, email, phone) VALUES (?, ?, ?)";
    private static final String SELECT_BY_ID =
            "SELECT id, full_name, email, phone, created_at FROM customer WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT id, full_name, email, phone, created_at FROM customer ORDER BY id DESC";
    private static final String EXISTS_BY_EMAIL =
            "SELECT EXISTS (SELECT 1 FROM customer WHERE email = ?)";
    private static final String EXISTS_BY_PHONE =
            "SELECT EXISTS (SELECT 1 FROM customer WHERE phone = ?)";

    private static final RowMapper<Customer> ROW_MAPPER = (rs, rowNum) -> Customer.builder()
            .id(rs.getLong("id"))
            .fullName(rs.getString("full_name"))
            .email(rs.getString("email"))
            .phone(rs.getString("phone"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    /**
     * Inserts the row, reads back the id MySQL generated, then loads the full row so the
     * creation time set by the database is included.
     *
     * @param customer the customer to insert, without an id
     * @return the saved customer
     */
    @Override
    public Customer save(Customer customer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            return statement;
        }, keyHolder);
        Long id = Objects.requireNonNull(keyHolder.getKey()).longValue();
        return findById(id).orElseThrow();
    }

    /**
     * Finds a customer by id.
     *
     * @param id the customer id
     * @return the customer, or empty if none has this id
     */
    @Override
    public Optional<Customer> findById(Long id) {
        return jdbcTemplate.query(SELECT_BY_ID, ROW_MAPPER, id).stream().findFirst();
    }

    /**
     * Returns all customers, newest first.
     *
     * @return the customers, or an empty list
     */
    @Override
    public List<Customer> findAll() {
        return jdbcTemplate.query(SELECT_ALL, ROW_MAPPER);
    }

    /**
     * Checks whether an email is already used.
     *
     * @param email the email, in lowercase
     * @return {@code true} if a customer has this email
     */
    @Override
    public boolean existsByEmail(String email) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EXISTS_BY_EMAIL, Boolean.class, email));
    }

    /**
     * Checks whether a phone number is already used.
     *
     * @param phone the phone number
     * @return {@code true} if a customer has this phone number
     */
    @Override
    public boolean existsByPhone(String phone) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EXISTS_BY_PHONE, Boolean.class, phone));
    }
}
