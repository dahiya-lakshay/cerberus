package com.jtg.parkinglot.repository;

import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.enums.SpotType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    /**
     * Finds the first available spot of an EXACT spot type, ordered by
     * floor then spot number (i.e. the "nearest" free spot of that type).
     *
     * PESSIMISTIC_WRITE takes a row lock (SELECT ... FOR UPDATE) so that
     * if two entry requests race for the same last-available spot, the
     * second transaction blocks until the first commits (and then no
     * longer sees it as available) rather than both succeeding and
     * double-booking the spot.
     *
     * Note: we deliberately query one exact type at a time (rather than an
     * IN clause across multiple types) because ordering by an enum stored
     * as a STRING would sort alphabetically (LARGE, MEDIUM, SMALL) and NOT
     * by actual size — the size-fallback logic (try exact size, then the
     * next size up) lives in SpotAssignmentService instead, which calls
     * this method once per candidate type in the correct order.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM ParkingSpot s
            WHERE s.occupied = false
              AND s.spotType = :spotType
            ORDER BY s.floor.floorNumber ASC, s.spotNumber ASC
            """)
    List<ParkingSpot> findAvailableSpotsByExactType(@Param("spotType") SpotType spotType);

    default Optional<ParkingSpot> findFirstAvailableSpotOfExactType(SpotType spotType) {
        List<ParkingSpot> candidates = findAvailableSpotsByExactType(spotType);
        return candidates.stream().findFirst();
    }

    long countByFloorIdAndSpotTypeAndOccupied(Long floorId, SpotType spotType, boolean occupied);

    List<ParkingSpot> findByFloorId(Long floorId);
}
