package com.afn.busbooking.controller;

import com.afn.busbooking.dto.*;
import com.afn.busbooking.service.BookingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody CreateBookingRequest request) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(bookingService.createBooking(request));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));

        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "One or more selected seats are already booked"));
        }
    }

    @GetMapping("/{bookingCode}")
    public ResponseEntity<?> getBooking(
            @PathVariable String bookingCode) {

        try {
            return ResponseEntity.ok(
                    bookingService.getBooking(bookingCode));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
