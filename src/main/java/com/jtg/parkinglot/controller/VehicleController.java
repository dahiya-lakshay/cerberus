package com.jtg.parkinglot.controller;

import com.jtg.parkinglot.dto.TicketResponse;
import com.jtg.parkinglot.dto.VehicleEntryRequest;
import com.jtg.parkinglot.service.ParkingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final ParkingService parkingService;

    public VehicleController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    /**
     * POST /api/vehicles/entry
     * 201 Created — new ticket issued and spot assigned.
     * 409 Conflict — lot full for that vehicle size, or vehicle already parked.
     */
    @PostMapping("/entry")
    public ResponseEntity<TicketResponse> enter(@Valid @RequestBody VehicleEntryRequest request) {
        TicketResponse response = parkingService.enter(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
