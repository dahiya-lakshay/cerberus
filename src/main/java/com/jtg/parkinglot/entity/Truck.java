package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.enums.VehicleType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("TRUCK")
@NoArgsConstructor
public class Truck extends Vehicle {

    public Truck(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.LARGE;
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.TRUCK;
    }
}
