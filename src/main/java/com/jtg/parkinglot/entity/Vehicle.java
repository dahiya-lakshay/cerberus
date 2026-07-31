package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.enums.VehicleType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Abstract root of the Vehicle hierarchy.
 *
 * Uses SINGLE_TABLE inheritance (one "vehicles" table, discriminated by
 * vehicle_type) rather than JOINED, since the subclasses add no extra
 * columns of their own here — they only differ in behaviour
 * (getRequiredSpotType()). This keeps lookups a single, cheap query.
 *
 * Polymorphism in action: ParkingService never checks "if this is a Car"
 * anywhere — it just calls vehicle.getRequiredSpotType() and lets each
 * subclass answer for itself.
 */
@Entity
@Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_number", nullable = false, unique = true, length = 20)
    private String plateNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Vehicle(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    /**
     * The minimum spot size this vehicle needs. A vehicle may also be
     * parked in any spot of a larger size (see ParkingSpot#canFit), but
     * never a smaller one.
     */
    @Transient
    public abstract SpotType getRequiredSpotType();

    @Transient
    public abstract VehicleType getVehicleType();
}
