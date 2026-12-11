package com.eventlab.booking.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BookingResponseDTO {

    private Long id;
    private Long eventId;
    private String participantName;
    private String participantEmail;
    private LocalDateTime createdAt;
}