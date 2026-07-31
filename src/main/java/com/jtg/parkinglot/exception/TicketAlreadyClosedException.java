package com.jtg.parkinglot.exception;

/** Thrown when attempting to exit a ticket that has already been closed. Maps to HTTP 400. */
public class TicketAlreadyClosedException extends RuntimeException {
    public TicketAlreadyClosedException(String message) {
        super(message);
    }
}
