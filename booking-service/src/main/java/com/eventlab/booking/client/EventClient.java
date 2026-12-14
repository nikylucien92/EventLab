package com.eventlab.booking.client;

import com.eventlab.booking.dto.EventResponseDTO;
import com.eventlab.booking.exceptions.EventNotFoundException;
import com.eventlab.booking.exceptions.EventServiceException;
import com.eventlab.booking.exceptions.EventServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

@Component
public class EventClient {

    private final RestClient restClient;

    public EventClient(@Value("${event.service.url}") String eventServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(eventServiceUrl)
                .build();
    }

    public EventResponseDTO getEventById(Long eventId) {

        try {
            return restClient.get()
                    .uri("/api/events/{id}", eventId)
                    .retrieve()
                    .body(EventResponseDTO.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new EventNotFoundException(
                    "Event not found with ID: " + eventId
            );

        } catch (ResourceAccessException ex) {

            throw new EventServiceUnavailableException(
                    "Event Service is currently unavailable"
            );

        } catch (HttpServerErrorException ex) {

            throw new EventServiceException(
                    "An internal error occurred in Event Service"
            );
        }
    }
}