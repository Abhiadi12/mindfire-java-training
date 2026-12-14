package com.example.crudapp.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {
    public final JdbcTemplate jdbc;
    public BookingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbcTemplate;
    }

    public int updateBooking(int id, String name) {
        return jdbc.update("UPDATE booking SET guest = ? WHERE id = ?", name, id);
    }
}
