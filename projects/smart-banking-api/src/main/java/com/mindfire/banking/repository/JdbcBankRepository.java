package com.mindfire.banking.repository;

import com.mindfire.banking.entity.Bank;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * {@link BankRepository} built on {@link JdbcTemplate}.
 */
@Repository
@RequiredArgsConstructor
public class JdbcBankRepository implements BankRepository {

    private static final String SELECT_BY_CODE =
            "SELECT id, name, code, created_at FROM bank WHERE code = ?";

    private static final RowMapper<Bank> ROW_MAPPER = (rs, rowNum) -> Bank.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .code(rs.getString("code"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    private final JdbcTemplate jdbcTemplate;

    /**
     * Finds a bank by its code.
     *
     * @param code the bank code
     * @return the bank, or empty if no bank has this code
     */
    @Override
    public Optional<Bank> findByCode(String code) {
        return jdbcTemplate.query(SELECT_BY_CODE, ROW_MAPPER, code).stream().findFirst();
    }
}
