package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SpotResponse {
    private Long id;
    private Integer spotNumber;
    private String spotType;
    private boolean occupied;
    private Integer floorNumber;
}
