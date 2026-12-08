package com.example.crudapp.controller;

import com.example.crudapp.model.Room;
import com.example.crudapp.services.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final BookingService bookingService;

    public RoomController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping // can have status as query param
    public List<Room> findAll(@RequestParam(required = false) String status) {
        return  bookingService.getAllRooms(status);
    }

    @GetMapping("/{id}")
    public Room findById(@PathVariable int id) {
        return bookingService.getRoom(id);
    }

    @PostMapping
    public ResponseEntity<Room> createRoom(@RequestBody Room room) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createRoom(room));
    }

    @PutMapping("/{id}/price")
    public ResponseEntity<String> updateRoomPrice(@PathVariable int id, @RequestParam int price) {
        bookingService.updatePrice(id, price);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public  ResponseEntity<Void> deleteRoom(@PathVariable int id) {
        bookingService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/book")
    public String book(@PathVariable int id, @RequestParam(required = false) String guest) {
        bookingService.bookRoom(id, guest);
        return "Room " + id + " booked for " + guest;
    }
}
