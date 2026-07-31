package com.jtg.parkinglot.controller;

import com.jtg.parkinglot.dto.AddFloorRequest;
import com.jtg.parkinglot.dto.AddSpotsRequest;
import com.jtg.parkinglot.dto.FloorResponse;
import com.jtg.parkinglot.dto.SpotResponse;
import com.jtg.parkinglot.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/floors")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** POST /api/admin/floors — 201 Created. 400 if the floor number already exists. */
    @PostMapping
    public ResponseEntity<FloorResponse> addFloor(@Valid @RequestBody AddFloorRequest request) {
        FloorResponse floor = adminService.addFloor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(floor);
    }

    /** POST /api/admin/floors/{floorId}/spots — 201 Created. 404 if the floor doesn't exist. */
    @PostMapping("/{floorId}/spots")
    public ResponseEntity<List<SpotResponse>> addSpots(@PathVariable Long floorId,
                                                        @Valid @RequestBody AddSpotsRequest request) {
        List<SpotResponse> spots = adminService.addSpots(floorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(spots);
    }
}
