package com.eventlab.booking.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestDTO {

    @NotNull(message="Event ID is required")
    @Positive(message = "Event ID must be positive")
    private Long eventId;

    @NotBlank(message = "Participant name is required")
    @Size(max = 100, message = "Participant name is too long")
    private String participantName;

    @NotBlank(message = "Participant email is required")
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Participant email is too long")
    private String participantEmail;
}
