package com.eventlab.booking.mapper;

import com.eventlab.booking.dto.BookingRequestDTO;
import com.eventlab.booking.dto.BookingResponseDTO;
import com.eventlab.booking.entity.Booking;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public Booking toEntity(BookingRequestDTO bookingDto){

        return new Booking(
                bookingDto.getEventId(), bookingDto.getParticipantName(), bookingDto.getParticipantEmail()
        );
    }

    public BookingResponseDTO toDTO(Booking booking){
        return new BookingResponseDTO(
                booking.getId(), booking.getEventId(), booking.getParticipantName(), booking.getParticipantEmail(),
                booking.getCreatedAt()
        );
    }

}
