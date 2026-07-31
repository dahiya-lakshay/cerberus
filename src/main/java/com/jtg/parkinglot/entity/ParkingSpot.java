package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.SpotType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "parking_spots",
        uniqueConstraints = @UniqueConstraint(columnNames = {"floor_id", "spot_number"}),
        indexes = {
                // Speeds up "find first available spot of type X" — the hottest
                // read path in the whole system (runs on every vehicle entry).
                @Index(name = "idx_spot_type_occupied", columnList = "spot_type, occupied")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spot_number", nullable = false)
    private Integer spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "spot_type", nullable = false, length = 20)
    private SpotType spotType;

    @Column(name = "occupied", nullable = false)
    private boolean occupied = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "floor_id", nullable = false)
    private Floor floor;

    /**
     * Optimistic locking version. Combined with the pessimistic-lock query
     * in ParkingSpotRepository (findFirstAvailableSpot), this guards
     * against two simultaneous entry requests being assigned the same
     * spot under concurrent load.
     */
    @Version
    private Long version;

    public ParkingSpot(Integer spotNumber, SpotType spotType, Floor floor) {
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.floor = floor;
    }

    /**
     * A vehicle can use this spot if the spot's size is >= the vehicle's
     * required size (a Truck needs LARGE; a Bike can use SMALL/MEDIUM/LARGE).
     * Enum ordinal comparison works here because SpotType is declared in
     * ascending size order: SMALL, MEDIUM, LARGE.
     */
    public boolean canFit(SpotType requiredType) {
        return this.spotType.ordinal() >= requiredType.ordinal();
    }
}
