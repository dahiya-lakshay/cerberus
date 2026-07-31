package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.enums.VehicleType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("BIKE")
@NoArgsConstructor
public class Bike extends Vehicle {

    public Bike(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.SMALL;
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.BIKE;
    }
}
