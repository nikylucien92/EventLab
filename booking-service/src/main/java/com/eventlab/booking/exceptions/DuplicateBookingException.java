package com.eventlab.booking.exceptions;

public class DuplicateBookingException extends RuntimeException{

    public DuplicateBookingException(String message){
        super(message);
    }

}
