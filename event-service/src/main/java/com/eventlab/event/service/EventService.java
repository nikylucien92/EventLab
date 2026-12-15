package com.eventlab.event.service;

import com.eventlab.event.Dto.EventRequestDTO;
import com.eventlab.event.Dto.EventResponseDTO;
import com.eventlab.event.entity.Event;
import com.eventlab.event.exception.DuplicateEventException;
import com.eventlab.event.mapper.EventMapper;
import com.eventlab.event.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EventService {

	private final EventRepository eventRepository;
	private final EventMapper eventMapper;

	public List<EventResponseDTO> getAllEvents(){

		return eventRepository.findAll()
				.stream()
				.map(eventMapper :: toDto)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public EventResponseDTO getEventById(Long id) {

		Event event = eventRepository.findById(id)
				.orElseThrow(() ->
						new EntityNotFoundException(
								"Evento non trovato con ID: " + id
						)
				);

		return eventMapper.toDto(event);
	}

	public EventResponseDTO createEvent(EventRequestDTO eventRequestDTO) {

    if (eventRequestDTO.getTitle() == null || eventRequestDTO.getTitle().trim().isEmpty()) {
        throw new IllegalArgumentException("Il titolo dell'evento è obbligatorio");
    }

    if (eventRepository.existsByTitle(eventRequestDTO.getTitle())) {
        throw new DuplicateEventException("Esiste già un evento con titolo : " + eventRequestDTO.getTitle());
    }
		Event event=eventMapper.toEntity(eventRequestDTO);
		eventRepository.save(event);
		return eventMapper.toDto(event);
	}

	public EventResponseDTO updateEvent(Long id, EventRequestDTO eventRequestDTO) {
		Event event = eventRepository.findById(id)
				.orElseThrow(() ->
						new EntityNotFoundException(
								"Evento non trovato con ID: " )
				);

		if (eventRepository.existsByTitleAndIdEventNot(
				eventRequestDTO.getTitle(), id)) {

			throw new DuplicateEventException(
					"Esiste già un altro evento con titolo: "
							+ eventRequestDTO.getTitle()
			);
		}

		event.setTitle(eventRequestDTO.getTitle());
		event.setDescription(eventRequestDTO.getDescription());
		event.setEventDate(eventRequestDTO.getEventDate());
		event.setLocation(eventRequestDTO.getLocation());
		event.setMaxSeats(eventRequestDTO.getMaxSeats());

		Event updatedEvent = eventRepository.save(event);

		return eventMapper.toDto(updatedEvent);
	}
}

