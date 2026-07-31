package com.jtg.parkinglot.exception;

/** Thrown when no eligible spot is available anywhere in the lot. Maps to HTTP 409. */
public class LotFullException extends RuntimeException {
    public LotFullException(String message) {
        super(message);
    }
}
