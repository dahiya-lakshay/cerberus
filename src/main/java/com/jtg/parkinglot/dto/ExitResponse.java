package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@AllArgsConstructor
public class ExitResponse {
    private Long ticketId;
    private String plateNumber;
    private Instant entryTime;
    private Instant exitTime;
    private long billableHours;
    private BigDecimal fee;
}
