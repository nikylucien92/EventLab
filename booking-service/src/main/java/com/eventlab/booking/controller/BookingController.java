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

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> bookEvent(@RequestBody BookingRequestDTO requestDto){

        try{
            BookingResponseDTO response = service.bookEvent(requestDto);
            return  ResponseEntity.status(HttpStatus.CREATED).body(response);
        }catch (DuplicateBookingException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<BookingResponseDTO>> getEventBookings(
            @PathVariable Long eventId){

        return ResponseEntity.ok(
                service.getEventBookings(eventId)
        );

    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long bookingId){

        try{
            service.deleteBooking(bookingId);
            return ResponseEntity.noContent().build();
        }catch (BookingNotFoundException e){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        }

    }

    @GetMapping("/event/{eventId}/count")
    public ResponseEntity<Long> getActiveBookings(
            @PathVariable Long eventId){

        return ResponseEntity.ok(service.getActiveBookings(eventId));

    }



}
