package com.eventlab.booking.exceptions;

public class EventServiceException extends RuntimeException {

    public EventServiceException(String message) {
        super(message);
    }
}