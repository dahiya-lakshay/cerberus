package com.jtg.parkinglot.enums;

/**
 * Represents both the size category of a parking spot and the size
 * category required by a vehicle. Using a single shared enum keeps the
 * "does this vehicle fit in this spot" comparison a simple ordinal check
 * (see ParkingSpot#canFit).
 *
 * Ordering matters: SMALL < MEDIUM < LARGE, so a vehicle can always park
 * in a spot whose ordinal is >= its own required size.
 */
public enum SpotType {
    SMALL,
    MEDIUM,
    LARGE
}
