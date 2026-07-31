package com.jtg.parkinglot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddFloorRequest {

    @NotNull(message = "floorNumber is required")
    private Integer floorNumber;

    private String name;
}
