package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FloorSummaryResponse {
    private Long floorId;
    private Integer floorNumber;
    private String name;
    private long totalSpots;
    private long occupiedSpots;
    private long availableSpots;
}
