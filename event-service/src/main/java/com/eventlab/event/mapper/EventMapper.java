package com.eventlab.event.mapper;

import com.eventlab.event.Dto.EventRequestDTO;
import com.eventlab.event.Dto.EventResponseDTO;
import com.eventlab.event.entity.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

	public Event toEntity(EventRequestDTO dto) {

		return new Event(
				dto.getTitle(),
				dto.getDescription(),
				dto.getEventDate(),
				dto.getLocation(),
				dto.getMaxSeats()

		);
	}

	public EventResponseDTO toDto(Event event) {
		return new EventResponseDTO(
				event.getIdEvent(),
				event.getTitle(),
				event.getDescription(),
				event.getEventDate(),
				event.getLocation(),
				event.getMaxSeats()
		);
	}
}
