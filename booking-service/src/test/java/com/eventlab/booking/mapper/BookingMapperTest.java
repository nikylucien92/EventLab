package com.eventlab.booking.mapper;

import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.entity.Booking;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BookingMapperTest {

    @Test
    void shouldConvertRequestDTOToEntity(){

        //Arrange
        BookingMapper mapper = new BookingMapper();

        BookingRequestDTO request = new BookingRequestDTO(
                7L,
                "Mario Rossi",
                "mario@example.it"
        );

        //Act
        Booking booking = mapper.toEntity(request);

        //Assert
        assertEquals(7L,booking.getEventId());
        assertEquals("Mario Rossi",booking.getParticipantName());
        assertEquals("mario@example.it",booking.getParticipantEmail());

    }

    @Test
    void shouldConvertEntityToResponseDTO() {

        BookingMapper mapper = new BookingMapper();


        // Arrange
        Booking entity = new Booking(
                4L,
                "Giuseppe Verdi",
                "giuseppe.verdi@email.it"
        );

        LocalDateTime createdAt = LocalDateTime.of(
                2026, 12, 14, 15, 30
        );

        ReflectionTestUtils.setField(entity, "id", 1L);
        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        // Act
        BookingResponseDTO response = mapper.toDTO(entity);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals(4L, response.getEventId());
        assertEquals("Giuseppe Verdi", response.getParticipantName());
        assertEquals("giuseppe.verdi@email.it", response.getParticipantEmail());
        assertEquals(createdAt, response.getCreatedAt());
    }

}
