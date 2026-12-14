package com.eventlab.booking.exceptions;

public class EventFullException extends RuntimeException {

    public EventFullException(String message) {
        super(message);
    }
}