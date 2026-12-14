package com.eventlab.event.controller;


import com.eventlab.event.Dto.EventRequestDTO;
import com.eventlab.event.Dto.EventResponseDTO;
import com.eventlab.event.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

	private final EventService eventService;

	@GetMapping
	public ResponseEntity<List<EventResponseDTO>> getAllEvents() {

		return ResponseEntity.ok(eventService.getAllEvents());

	}

	@GetMapping("/{id}")
	public ResponseEntity<EventResponseDTO> getEventById(@PathVariable Long id) {

		return ResponseEntity.ok(eventService.getEventById(id));
	}

	@PostMapping
	public ResponseEntity<EventResponseDTO>createEvent(@Valid @RequestBody EventRequestDTO requestDto){
		EventResponseDTO response = eventService.createEvent(requestDto);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PutMapping("/{id}")
	public ResponseEntity<EventResponseDTO>updateEvent(@PathVariable Long id , @Valid @RequestBody EventRequestDTO dto){
		return ResponseEntity.ok(eventService.updateEvent(id, dto));
	}



}
