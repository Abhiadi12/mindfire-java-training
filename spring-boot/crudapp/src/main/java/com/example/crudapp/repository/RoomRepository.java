package com.example.crudapp.repository;

import com.example.crudapp.model.Room;
import com.example.crudapp.model.RoomType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RoomRepository {
    public final JdbcTemplate jdbc;
    public RoomRepository(JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbcTemplate;
    }

    // RowMapper: how ONE row becomes ONE Room object
    private static final RowMapper<Room> ROOM_MAPPER = (rs, rowNum) ->
            new Room(rs.getInt("id"),
                    RoomType.valueOf(rs.getString("type")),   // "DELUXE" → RoomType.DELUXE
                    rs.getInt("price"),
                    rs.getString("status"));

    // ---------- READ ----------
    public List<Room> findAll() {
        return jdbc.query("SELECT * FROM room", ROOM_MAPPER);
    }

    public Optional<Room> findById(int id) {
        return jdbc.query("SELECT * FROM room WHERE id = ?", ROOM_MAPPER, id)
                .stream().findFirst();                      // safe: empty Optional if not found
    }

    public List<Room> findByStatus(String status) {
        return jdbc.query("SELECT * FROM room WHERE status = ?", ROOM_MAPPER, status);
    }

    public int countFree() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM room WHERE status = 'FREE'", Integer.class);
    }

    // ---------- WRITE ----------
    public int save(Room r) {
        return jdbc.update("INSERT INTO room (id, type, price, status) VALUES (?, ?, ?, ?)",
                r.id(), r.type().name(), r.price(), r.status());   // enum → "DELUXE"
    }

    public int updatePrice(int id, int price) {
        return jdbc.update("UPDATE room SET price = ? WHERE id = ?", price, id);
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM room WHERE id = ?", id);
    }

    // ---------- BOOKING ----------
    // concurrency-safe: only updates if the room is STILL free
    public int markBooked(int id) {
        return jdbc.update("UPDATE room SET status = 'BOOKED' WHERE id = ? AND status = 'FREE'", id);
    }

    public void insertBooking(int roomId, String guest) {
        jdbc.update("INSERT INTO booking (room_id, guest) VALUES (?, ?)", roomId, guest);
    }
}
