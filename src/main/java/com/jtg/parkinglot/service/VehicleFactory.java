package com.jtg.parkinglot.service;

import com.jtg.parkinglot.entity.Bike;
import com.jtg.parkinglot.entity.Car;
import com.jtg.parkinglot.entity.Truck;
import com.jtg.parkinglot.entity.Vehicle;
import com.jtg.parkinglot.enums.VehicleType;
import com.jtg.parkinglot.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

/**
 * Factory pattern: centralizes "which Vehicle subclass do I instantiate
 * for this type" so callers (ParkingService, tests) never do their own
 * if/else on VehicleType.
 */
@Component
public class VehicleFactory {

    public Vehicle create(VehicleType type, String plateNumber) {
        return switch (type) {
            case CAR -> new Car(plateNumber);
            case BIKE -> new Bike(plateNumber);
            case TRUCK -> new Truck(plateNumber);
            default -> throw new InvalidRequestException("Unsupported vehicle type: " + type);
        };
    }
}
