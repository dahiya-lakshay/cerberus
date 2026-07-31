package com.jtg.parkinglot.service;

import com.jtg.parkinglot.dto.AddFloorRequest;
import com.jtg.parkinglot.dto.AddSpotsRequest;
import com.jtg.parkinglot.dto.FloorResponse;
import com.jtg.parkinglot.dto.SpotResponse;
import com.jtg.parkinglot.entity.Floor;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.exception.InvalidRequestException;
import com.jtg.parkinglot.exception.ResourceNotFoundException;
import com.jtg.parkinglot.repository.FloorRepository;
import com.jtg.parkinglot.repository.ParkingSpotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final FloorRepository floorRepository;
    private final ParkingSpotRepository parkingSpotRepository;

    public AdminService(FloorRepository floorRepository, ParkingSpotRepository parkingSpotRepository) {
        this.floorRepository = floorRepository;
        this.parkingSpotRepository = parkingSpotRepository;
    }

    @Transactional
    public FloorResponse addFloor(AddFloorRequest request) {
        floorRepository.findByFloorNumber(request.getFloorNumber()).ifPresent(f -> {
            throw new InvalidRequestException("Floor " + request.getFloorNumber() + " already exists");
        });

        Floor floor = new Floor(request.getFloorNumber(), request.getName());
        Floor saved = floorRepository.save(floor);
        return new FloorResponse(saved.getId(), saved.getFloorNumber(), saved.getName());
    }

    @Transactional
    public List<SpotResponse> addSpots(Long floorId, AddSpotsRequest request) {
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new ResourceNotFoundException("Floor not found: " + floorId));

        int nextSpotNumber = parkingSpotRepository.findByFloorId(floorId).size() + 1;

        List<ParkingSpot> toCreate = new ArrayList<>();
        for (int i = 0; i < request.getCount(); i++) {
            toCreate.add(new ParkingSpot(nextSpotNumber + i, request.getSpotType(), floor));
        }
        List<ParkingSpot> saved = parkingSpotRepository.saveAll(toCreate);

        return saved.stream()
                .map(s -> new SpotResponse(s.getId(), s.getSpotNumber(), s.getSpotType().name(), s.isOccupied(), floor.getFloorNumber()))
                .collect(Collectors.toList());
    }
}
