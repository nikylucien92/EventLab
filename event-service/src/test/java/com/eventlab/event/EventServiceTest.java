package com.eventlab.event;

import com.eventlab.event.Dto.EventRequestDTO;
import com.eventlab.event.Dto.EventResponseDTO;
import com.eventlab.event.entity.Event;
import com.eventlab.event.mapper.EventMapper;
import com.eventlab.event.repository.EventRepository;
import com.eventlab.event.service.EventService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class EventServiceTest {

	@Mock
	EventRepository eventRepository;
	@Mock
	private EventMapper eventMapper;

	@InjectMocks
	private EventService eventService;

	@Test
	void createEvent_shouldSaveEventWithValidData(){

		EventRequestDTO requestDTO = new EventRequestDTO();
		requestDTO.setTitle("Concerto Rock");
		requestDTO.setDescription("Evento musicale");
		requestDTO.setEventDate(LocalDateTime.of(2027, 5, 20, 20, 0));
		requestDTO.setLocation("Napoli");
		requestDTO.setMaxSeats(100L);

		Event event = new Event();
		event.setTitle("Concerto Rock");
		event.setDescription("Evento musicale");
		event.setEventDate(LocalDateTime.of(2027, 5, 20, 20, 0));
		event.setLocation("Napoli");
		event.setMaxSeats(100L);

		EventResponseDTO responseDTO = new EventResponseDTO();
		responseDTO.setTitle("Concerto Rock");
		responseDTO.setLocation("Napoli");
		responseDTO.setMaxSeats(100L);

		when(eventMapper.toEntity(requestDTO)).thenReturn(event);
		when(eventRepository.save(event)).thenReturn(event);
		when(eventMapper.toDto(event)).thenReturn(responseDTO);

		EventResponseDTO result = eventService.createEvent(requestDTO);
		assertNotNull(result);
		assertEquals("Concerto Rock", result.getTitle());
		assertEquals("Napoli", result.getLocation());
		assertEquals(100L, result.getMaxSeats());

		verify(eventMapper).toEntity(requestDTO);
		verify(eventRepository).save(event);
		verify(eventMapper).toDto(event);

	}

	@Test
	void createEvent_shouldThrowExceptionWhenTitleIsMissing(){

		EventRequestDTO requestDTO = new EventRequestDTO();

		requestDTO.setTitle(null);
		requestDTO.setDescription("Concerto musicale");
		requestDTO.setEventDate(
				LocalDateTime.of(2027, 5, 20, 20, 0)
		);
		requestDTO.setLocation("Napoli");
		requestDTO.setMaxSeats(100L);

		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
				() -> eventService.createEvent(requestDTO)
		);

		// Verifichiamo messaggio restituito
		assertEquals(
				"Il titolo dell'evento è obbligatorio",
				exception.getMessage()
		);

		verifyNoInteractions(eventMapper);
		verifyNoInteractions(eventRepository);
	}

	@Test
	@DisplayName("Creazione evento senza description")
	void createEventWithoutDescription() {

		//  simuliamo la richiesta del frontend
		EventRequestDTO requestDTO = new EventRequestDTO();
		requestDTO.setTitle("Concerto Rock");
		requestDTO.setDescription(null);
		requestDTO.setEventDate(LocalDateTime.now().plusDays(5));
		requestDTO.setLocation("Napoli");
		requestDTO.setMaxSeats(100L);

		//entity che verrà salvata
		Event event = new Event();
		event.setTitle(requestDTO.getTitle());
		event.setDescription(null);
		event.setEventDate(requestDTO.getEventDate());
		event.setLocation(requestDTO.getLocation());
		event.setMaxSeats(requestDTO.getMaxSeats());

		EventResponseDTO responseDTO = new EventResponseDTO();
		responseDTO.setTitle("Concerto Rock");
		responseDTO.setDescription(null);
		responseDTO.setLocation("Napoli");
		responseDTO.setMaxSeats(100L);

		when(eventMapper.toEntity(requestDTO)).thenReturn(event);
		when(eventRepository.save(event)).thenReturn(event);
		when(eventMapper.toDto(event)).thenReturn(responseDTO);

		EventResponseDTO response = eventService.createEvent(requestDTO);

		assertNotNull(response);
		assertEquals("Concerto Rock", response.getTitle());
		assertNull(response.getDescription());

		verify(eventRepository, times(1)).save(event);
		verify(eventMapper, times(1)).toDto(event);

	}

}
