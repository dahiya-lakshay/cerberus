package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.enums.VehicleType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("CAR")
@NoArgsConstructor
public class Car extends Vehicle {

    public Car(String plateNumber) {
        super(plateNumber);
    }

    @Override
    public SpotType getRequiredSpotType() {
        return SpotType.MEDIUM;
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.CAR;
    }
}
