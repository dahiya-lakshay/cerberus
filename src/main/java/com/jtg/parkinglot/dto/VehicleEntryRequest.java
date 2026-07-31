package com.jtg.parkinglot.dto;

import com.jtg.parkinglot.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleEntryRequest {

    @NotNull(message = "vehicleType is required")
    private VehicleType vehicleType;

    @NotBlank(message = "plateNumber is required")
    private String plateNumber;
}
