package com.jtg.parkinglot.exception;

/** Thrown when a vehicle with an active ticket tries to enter again. Maps to HTTP 409. */
public class VehicleAlreadyParkedException extends RuntimeException {
    public VehicleAlreadyParkedException(String message) {
        super(message);
    }
}
