package com.example.crudapp.controller;

import com.example.crudapp.services.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/booking")
public class BookingController {
    // updateBooking
    //
    // guestName
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PutMapping("/{id}/{guestName}")
    public ResponseEntity<String> updateBooking(@PathVariable int id, @PathVariable String guestName) {
        bookingService.updateBooking(id, guestName);
        return ResponseEntity.ok().build();
    }

}
