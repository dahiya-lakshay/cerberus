package com.jtg.parkinglot.service;

import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.entity.Vehicle;
import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.exception.LotFullException;
import com.jtg.parkinglot.repository.ParkingSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Encapsulates the "which spot does this vehicle get" decision, kept
 * separate from ParkingService so the assignment algorithm (and its
 * locking strategy) can be tested and reasoned about in isolation.
 */
@Service
public class SpotAssignmentService {

    private final ParkingSpotRepository parkingSpotRepository;

    public SpotAssignmentService(ParkingSpotRepository parkingSpotRepository) {
        this.parkingSpotRepository = parkingSpotRepository;
    }

    /**
     * Tries the vehicle's exact required size first, then progressively
     * larger sizes (a Car may take a LARGE spot if no MEDIUM is free, but
     * a Truck will never be offered a SMALL/MEDIUM spot).
     *
     * Runs inside the caller's transaction so the PESSIMISTIC_WRITE row
     * lock taken here is held until the whole entry flow (spot update +
     * ticket creation) commits.
     */
    @Transactional
    public ParkingSpot assignSpotFor(Vehicle vehicle) {
        SpotType[] allSizesBySizeAscending = SpotType.values(); // SMALL, MEDIUM, LARGE
        int startIndex = vehicle.getRequiredSpotType().ordinal();

        for (int i = startIndex; i < allSizesBySizeAscending.length; i++) {
            SpotType candidateType = allSizesBySizeAscending[i];
            Optional<ParkingSpot> spot = parkingSpotRepository.findFirstAvailableSpotOfExactType(candidateType);
            if (spot.isPresent()) {
                ParkingSpot assigned = spot.get();
                assigned.setOccupied(true);
                return parkingSpotRepository.save(assigned);
            }
        }

        throw new LotFullException(
                "No available spot of size " + vehicle.getRequiredSpotType() + " or larger for vehicle " + vehicle.getPlateNumber());
    }

    @Transactional
    public void releaseSpot(ParkingSpot spot) {
        spot.setOccupied(false);
        parkingSpotRepository.save(spot);
    }
}
