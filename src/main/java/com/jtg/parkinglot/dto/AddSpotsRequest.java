package com.jtg.parkinglot.dto;

import com.jtg.parkinglot.enums.SpotType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddSpotsRequest {

    @NotNull(message = "spotType is required")
    private SpotType spotType;

    @NotNull(message = "count is required")
    @Min(value = 1, message = "count must be at least 1")
    private Integer count;
}
