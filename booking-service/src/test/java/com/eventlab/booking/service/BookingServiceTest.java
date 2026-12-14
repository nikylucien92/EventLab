package com.eventlab.booking.service;

import com.eventlab.booking.client.EventClient;
import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.dto.EventResponseDTO;
import com.eventlab.booking.entity.Booking;
import com.eventlab.booking.exceptions.*;
import com.eventlab.booking.mapper.BookingMapper;
import com.eventlab.booking.repository.BookingRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository repo;

    @Mock
    private EventClient eventClient;

    @Mock
    private BookingMapper mapper;

    @InjectMocks
    private BookingService service;

    @Test
    void shouldBookEventSuccessfully() {

        // Arrange

        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Giuseppe Verdi",
                "giuseppe.verdi@email.it"
        );

        EventResponseDTO event = new EventResponseDTO();
        event.setId(4L);
        event.setEventDate(LocalDateTime.now().plusDays(1));
        event.setMaxSeats(10);

        Booking booking = new Booking(
                4L,
                "Giuseppe Verdi",
                "giuseppe.verdi@email.it"
        );

        BookingResponseDTO expectedResponse = new BookingResponseDTO(
                1L,
                4L,
                "Giuseppe Verdi",
                "giuseppe.verdi@email.it",
                LocalDateTime.now()
        );

        when(eventClient.getEventById(4L))
                .thenReturn(event);

        when(repo.existsByEventIdAndParticipantEmail(
                4L, "giuseppe.verdi@email.it"))
                .thenReturn(false);

        when(repo.countByEventId(4L))
                .thenReturn(3L);

        when(mapper.toEntity(request))
                .thenReturn(booking);

        when(repo.save(booking))
                .thenReturn(booking);

        when(mapper.toDTO(booking))
                .thenReturn(expectedResponse);

        // Act

        BookingResponseDTO response = service.bookEvent(request);

        // Assert

        assertEquals(expectedResponse, response);

        verify(repo).save(booking);
    }

    @Test
    void shouldRejectDuplicateBooking() {

        // Arrange

        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Giuseppe Verdi",
                "giuseppe.verdi@email.it"
        );

        EventResponseDTO event = new EventResponseDTO();
        event.setId(4L);
        event.setEventDate(LocalDateTime.now().plusDays(1));
        event.setMaxSeats(10);

        when(eventClient.getEventById(4L))
                .thenReturn(event);

        when(repo.existsByEventIdAndParticipantEmail(
                4L, "giuseppe.verdi@email.it"))
                .thenReturn(true);

        // Act & Assert

        assertThrows(DuplicateBookingException.class,
                () -> service.bookEvent(request));

        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenEventIsFull() {

        // Arrange
        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Mario Neri",
                "marioneri@email.it"
        );

        EventResponseDTO event = new EventResponseDTO();
        event.setId(4L);
        event.setEventDate(LocalDateTime.now().plusDays(1));
        event.setMaxSeats(10);

        when(eventClient.getEventById(4L))
                .thenReturn(event);

        when(repo.existsByEventIdAndParticipantEmail(
                4L, "marioneri@email.it"))
                .thenReturn(false);

        when(repo.countByEventId(4L))
                .thenReturn(10L);

        // Act & Assert
        assertThrows(EventFullException.class,
                () -> service.bookEvent(request));

        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenEventIsExpired(){

        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Mario Neri",
                "marioneri@email.it"
        );

        EventResponseDTO event = new EventResponseDTO();
        event.setId(4L);
        event.setEventDate(LocalDateTime.now().minusDays(1));
        event.setMaxSeats(10);


        when(eventClient.getEventById(4L))
                .thenReturn(event);

        assertThrows(EventExpiredException.class,
                ()-> service.bookEvent(request));

        verify(repo, never()).save(any(Booking.class));

    }

    @Test
    void shouldRejectBookingWhenEventDoesNotExist() {

        // Arrange
        BookingRequestDTO request = new BookingRequestDTO(
                999L,
                "Mario Neri",
                "marioneri@email.it"
        );

        when(eventClient.getEventById(999L))
                .thenThrow(new EventNotFoundException(
                        "Event not found with ID: 999"
                ));

        // Act & Assert
        assertThrows(EventNotFoundException.class,
                () -> service.bookEvent(request));

        verifyNoInteractions(repo);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldRejectBookingWhenEventServiceIsUnavailable() {

        // Arrange
        BookingRequestDTO request = new BookingRequestDTO(
                4L,
                "Mario Neri",
                "marioneri@email.it"
        );

        when(eventClient.getEventById(4L))
                .thenThrow(new EventServiceUnavailableException(
                        "Event Service not available"
                ));

        assertThrows(EventServiceUnavailableException.class,
                () -> service.bookEvent(request));

        verifyNoInteractions(repo);
        verifyNoInteractions(mapper);

    }

    @Test
    void shouldDeleteBookingSuccessfully() {

        // Arrange
        Long bookingId = 1L;

        when(repo.existsById(bookingId))
                .thenReturn(true);

        // Act & Assert
        assertDoesNotThrow(() -> service.deleteBooking(bookingId));

        verify(repo).deleteById(bookingId);
    }

    @Test
    void shouldRejectDeletionWhenBookingDoesNotExist() {

        Long bookingId = 1L;

        when(repo.existsById(bookingId))
                .thenReturn(false);

        assertThrows(BookingNotFoundException.class,
                ()->service.deleteBooking(bookingId));

        verify(repo, never()).deleteById(anyLong());

    }

    @Test
    void shouldReturnActiveBookingsCount() {

        // Arrange
        Long eventId = 4L;

        when(repo.countByEventId(eventId))
                .thenReturn(5L);

        // Act
        long count = service.getActiveBookings(eventId);

        // Assert
        assertEquals(5L, count);

        verify(repo).countByEventId(eventId);
    }

    @Test
    void shouldReturnEventBookings() {

        // Arrange
        Long eventId = 4L;

        Booking booking1 = new Booking(
                eventId, "Mario Rossi", "mario@email.it"
        );

        Booking booking2 = new Booking(
                eventId, "Giuseppe Verdi", "giuseppe@email.it"
        );

        BookingResponseDTO dto1 = new BookingResponseDTO(
                1L, eventId, "Mario Rossi",
                "mario@email.it", LocalDateTime.now()
        );

        BookingResponseDTO dto2 = new BookingResponseDTO(
                2L, eventId, "Giuseppe Verdi",
                "giuseppe@email.it", LocalDateTime.now()
        );

        when(repo.findByEventId(eventId))
                .thenReturn(List.of(booking1, booking2));

        when(mapper.toDTO(booking1)).thenReturn(dto1);
        when(mapper.toDTO(booking2)).thenReturn(dto2);

        // Act
        List<BookingResponseDTO> response =
                service.getEventBookings(eventId);

        // Assert
        assertEquals(2, response.size());
        assertEquals(dto1, response.get(0));
        assertEquals(dto2, response.get(1));

        verify(repo).findByEventId(eventId);
        verify(mapper).toDTO(booking1);
        verify(mapper).toDTO(booking2);
    }

    @Test
    void shouldReturnEmptyListWhenNoBookingsExist() {

        // Arrange
        Long eventId = 4L;

        when(repo.findByEventId(eventId))
                .thenReturn(List.of());

        // Act
        List<BookingResponseDTO> response =
                service.getEventBookings(eventId);

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(repo).findByEventId(eventId);
        verifyNoInteractions(mapper);
    }
}