package com.eventlab.booking.client;

import com.eventlab.booking.dto.EventResponseDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EventClient {

    private final RestClient restClient;

    public EventClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081")
                .build();
    }

    public EventResponseDTO getEventById(Long eventId) {
        return restClient.get()
                .uri("/api/events/{id}", eventId)
                .retrieve()
                .body(EventResponseDTO.class);
    }
}