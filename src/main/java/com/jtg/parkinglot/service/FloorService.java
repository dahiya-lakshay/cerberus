package com.jtg.parkinglot.service;

import com.jtg.parkinglot.dto.FloorAvailabilityResponse;
import com.jtg.parkinglot.dto.FloorSummaryResponse;
import com.jtg.parkinglot.entity.Floor;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.exception.ResourceNotFoundException;
import com.jtg.parkinglot.repository.FloorRepository;
import com.jtg.parkinglot.repository.ParkingSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FloorService {

    private final FloorRepository floorRepository;
    private final ParkingSpotRepository parkingSpotRepository;

    public FloorService(FloorRepository floorRepository, ParkingSpotRepository parkingSpotRepository) {
        this.floorRepository = floorRepository;
        this.parkingSpotRepository = parkingSpotRepository;
    }

    @Transactional(readOnly = true)
    public FloorAvailabilityResponse getAvailability(Long floorId) {
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new ResourceNotFoundException("Floor not found: " + floorId));

        Map<String, Long> availableByType = new LinkedHashMap<>();
        long totalAvailable = 0;
        for (SpotType type : SpotType.values()) {
            long count = parkingSpotRepository.countByFloorIdAndSpotTypeAndOccupied(floorId, type, false);
            availableByType.put(type.name(), count);
            totalAvailable += count;
        }

        long totalSpots = parkingSpotRepository.findByFloorId(floorId).size();

        return new FloorAvailabilityResponse(floor.getId(), floor.getFloorNumber(), availableByType, totalAvailable, totalSpots);
    }

    @Transactional(readOnly = true)
    public List<FloorSummaryResponse> listFloors() {
        List<Floor> floors = floorRepository.findAll();
        return floors.stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    private FloorSummaryResponse toSummary(Floor floor) {
        List<ParkingSpot> spots = parkingSpotRepository.findByFloorId(floor.getId());
        long total = spots.size();
        long occupied = spots.stream().filter(ParkingSpot::isOccupied).count();
        long available = total - occupied;
        return new FloorSummaryResponse(floor.getId(), floor.getFloorNumber(), floor.getName(), total, occupied, available);
    }
}
