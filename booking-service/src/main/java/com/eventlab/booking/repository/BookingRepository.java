package com.eventlab.booking.repository;

import com.eventlab.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {

    List<Booking> findByEventId(Long eventId);
    long countByEventId(Long eventId);
    boolean existsByEventIdAndParticipantEmail(
            Long eventId, String participantEmail);
}
