package com.example.crudapp.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

public class GlobalExceptionHandler {
    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<String> notFound(RoomNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    // 409: business rule broken (room already booked)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> conflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    // 400: DB rejected the data (NOT NULL, CHECK, duplicate key...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> badData(DataIntegrityViolationException ex) {
        return ResponseEntity.badRequest()
                .body("Invalid data: " + ex.getMostSpecificCause().getMessage());
    }
}
