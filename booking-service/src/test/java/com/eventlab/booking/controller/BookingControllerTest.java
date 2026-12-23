package com.eventlab.booking.controller;

import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.security.SecurityConfig;
import com.eventlab.booking.service.BookingService;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnActiveBookingsCount() throws Exception {

        // Arrange
        Long eventId = 4L;

        when(service.getActiveBookings(eventId))
                .thenReturn(5L);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/event/4/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        verify(service).getActiveBookings(eventId);
    }

    @Test
    void shouldCreateBookingSuccessfully() throws Exception {

        // Arrange
        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Mario Rossi",
                "mario@email.it"
        );

        BookingResponseDTO response = new BookingResponseDTO(
                1L,
                4L,
                "Mario Rossi",
                "mario@email.it",
                LocalDateTime.now()
        );

        when(service.bookEvent(any(BookingRequestDTO.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().json(
                        objectMapper.writeValueAsString(response)
                ));

        verify(service).bookEvent(any(BookingRequestDTO.class));
    }

    @Test
    void shouldRejectBookingWithInvalidEmail() throws Exception {

        // Arrange
        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Mario Rossi",
                "invalid-email"
        );

        // Act & Assert
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("participantEmail: Invalid email format"));

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectUnauthorizedAccessToBookings() throws Exception {

        // Arrange
        Long eventId = 4L;

        // Act & Assert
        mockMvc.perform(get("/api/bookings/event/{eventId}", eventId))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }


}