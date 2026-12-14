package com.eventlab.booking.exceptions;

public class EventExpiredException extends RuntimeException {

    public EventExpiredException(String message) {
        super(message);
    }
}
