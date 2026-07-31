package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class FloorAvailabilityResponse {
    private Long floorId;
    private Integer floorNumber;
    private Map<String, Long> availableByType;
    private long totalAvailable;
    private long totalSpots;
}
