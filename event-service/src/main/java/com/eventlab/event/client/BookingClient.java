package com.eventlab.event.client;

import com.eventlab.event.exception.BookingServiceException;
import com.eventlab.event.exception.BookingServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BookingClient {

	private final RestClient restClient;

	public BookingClient(
			@Value("${booking.service.url}") String bookingServiceUrl) {

		SimpleClientHttpRequestFactory factory =
				new SimpleClientHttpRequestFactory();

		factory.setConnectTimeout(3000);
		factory.setReadTimeout(5000);

		this.restClient = RestClient.builder()
				.baseUrl(bookingServiceUrl)
				.requestFactory(factory)
				.build();
	}

	public long getActiveBookings(Long eventId) {
		try {
			Long count = restClient.get()
					.uri("/api/bookings/event/{id}/count", eventId)
					.retrieve()
					.body(Long.class);

			if (count == null || count < 0) {
				throw new BookingServiceException(
						"Invalid booking count received");
			}

			return count;

		} catch (ResourceAccessException ex) {
			throw new BookingServiceUnavailableException(
					"Booking Service is currently unavailable", ex);

		} catch (RestClientException ex) {
			throw new BookingServiceException(
					"An error occurred in Booking Service", ex);
		}
	}

}
