package com.jtg.parkinglot.exception;

/** Thrown for malformed/invalid input that isn't caught by bean validation. Maps to HTTP 400. */
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
