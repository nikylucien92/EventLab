package com.eventlab.booking.exceptions;

public class EventServiceUnavailableException extends RuntimeException {

    public EventServiceUnavailableException(String message) {
        super(message);
    }
}