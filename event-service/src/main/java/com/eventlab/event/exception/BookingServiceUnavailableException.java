package com.eventlab.event.exception;

public class BookingServiceUnavailableException extends RuntimeException{

	public BookingServiceUnavailableException(
			String message, Throwable cause) {
		super(message, cause);
	}

}
