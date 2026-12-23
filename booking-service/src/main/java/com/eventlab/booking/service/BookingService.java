package com.eventlab.booking.service;

import com.eventlab.booking.client.EventClient;
import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.dto.EventResponseDTO;
import com.eventlab.booking.entity.Booking;
import com.eventlab.booking.exceptions.BookingNotFoundException;
import com.eventlab.booking.exceptions.DuplicateBookingException;
import com.eventlab.booking.exceptions.EventExpiredException;
import com.eventlab.booking.exceptions.EventFullException;
import com.eventlab.booking.mapper.BookingMapper;
import com.eventlab.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final BookingMapper mapper;
    private final BookingRepository repo;
    private final EventClient eventClient;

    public BookingService(BookingMapper mapper,
                          BookingRepository repo,
                          EventClient eventClient) {
        this.mapper = mapper;
        this.repo = repo;
        this.eventClient = eventClient;
    }

    public synchronized BookingResponseDTO bookEvent(BookingRequestDTO request) {

        // Recupero dell'evento tramite Event Service
        EventResponseDTO event =
                eventClient.getEventById(request.getEventId());

        // Controllo data dell'evento
        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new EventExpiredException(
                    "Cannot book an event that has already started or expired"
            );
        }

        // Controllo prenotazione duplicata
        if (repo.existsByEventIdAndParticipantEmail(
                request.getEventId(),
                request.getParticipantEmail())) {

            throw new DuplicateBookingException(
                    "Participant has already booked this event"
            );
        }

        // Controllo capienza
        long activeBookings =
                repo.countByEventId(request.getEventId());

        if (activeBookings >= event.getMaxSeats()) {
            throw new EventFullException(
                    "No available seats for this event"
            );
        }

        // Salvataggio della prenotazione
        Booking booking = mapper.toEntity(request);
        Booking savedBooking = repo.save(booking);

        return mapper.toDTO(savedBooking);
    }

    public List<BookingResponseDTO> getEventBookings(Long eventId) {

        List<Booking> bookingList = repo.findByEventId(eventId);
        List<BookingResponseDTO> eventBookingList = new ArrayList<>();

        for (Booking b : bookingList) {
            eventBookingList.add(mapper.toDTO(b));
        }

        return eventBookingList;
    }

    public void deleteBooking(Long bookingId) {

        if (!repo.existsById(bookingId)) {

            throw new BookingNotFoundException(
                    "Booking not found with ID: " + bookingId
            );
        }

        repo.deleteById(bookingId);
    }

    public long getActiveBookings(Long eventId) {
        return repo.countByEventId(eventId);
    }
}
