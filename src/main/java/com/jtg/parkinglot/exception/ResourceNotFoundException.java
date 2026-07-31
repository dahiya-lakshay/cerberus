package com.jtg.parkinglot.exception;

/** Generic "not found" for tickets, floors, spots, vehicles. Maps to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
