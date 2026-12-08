package com.example.crudapp.services;

import com.example.crudapp.exception.RoomNotFoundException;
import com.example.crudapp.model.Room;
import com.example.crudapp.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {
    private final RoomRepository roomRepo;
    public BookingService(RoomRepository roomRepository) {
        this.roomRepo = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<Room> getAllRooms(String status) {
        return status == null ? roomRepo.findAll() : roomRepo.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public Room getRoom(int id) {
        return roomRepo.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));    // decision made in the SERVICE
    }

    @Transactional(readOnly = true)
    public int countFreeRooms() {
        return roomRepo.countFree();
    }

    @Transactional
    public Room createRoom(Room room) {
        roomRepo.save(room);
        return room;
    }

    @Transactional
    public void updatePrice(int id, int price) {
        int updated = roomRepo.updatePrice(id, price);
        if (updated == 0) {
            throw new RoomNotFoundException(id);                      // 0 rows → room didn't exist
        }
    }

    @Transactional
    public void deleteRoom(int id) {
        int deleted = roomRepo.delete(id);
        if (deleted == 0) {
            throw new RoomNotFoundException(id);
        }
    }

    @Transactional
    public void bookRoom(int roomId, String guest) {
        int updated = roomRepo.markBooked(roomId);                     // step 1
        if (updated == 0) {
            throw new IllegalStateException("Room " + roomId + " is not available");
        }
        roomRepo.insertBooking(roomId, guest);                         // step 2
    }
}
