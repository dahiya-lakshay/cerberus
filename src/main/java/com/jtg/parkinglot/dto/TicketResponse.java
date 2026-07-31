package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class TicketResponse {
    private Long ticketId;
    private String plateNumber;
    private String vehicleType;
    private Long spotId;
    private Integer spotNumber;
    private Integer floorNumber;
    private String spotType;
    private Instant entryTime;
}
