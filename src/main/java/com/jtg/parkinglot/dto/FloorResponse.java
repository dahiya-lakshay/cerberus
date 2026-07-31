package com.jtg.parkinglot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FloorResponse {
    private Long id;
    private Integer floorNumber;
    private String name;
}
