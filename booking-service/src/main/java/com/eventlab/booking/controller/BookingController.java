package com.eventlab.booking.controller;

import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.exceptions.BookingNotFoundException;
import com.eventlab.booking.exceptions.DuplicateBookingException;
import com.eventlab.booking.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BookingResponseDTO> bookEvent(
            @Valid @RequestBody BookingRequestDTO request) {

        BookingResponseDTO response = service.bookEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<BookingResponseDTO>> getEventBookings(
            @PathVariable Long eventId){

        return ResponseEntity.ok(
                service.getEventBookings(eventId)
        );

    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Long bookingId) {

        service.deleteBooking(bookingId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/event/{eventId}/count")
    public ResponseEntity<Long> getActiveBookings(
            @PathVariable Long eventId){

        return ResponseEntity.ok(service.getActiveBookings(eventId));

    }



}
