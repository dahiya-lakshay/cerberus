package com.jtg.parkinglot.controller;

import com.jtg.parkinglot.dto.FloorAvailabilityResponse;
import com.jtg.parkinglot.dto.FloorSummaryResponse;
import com.jtg.parkinglot.service.FloorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/floors")
public class FloorController {

    private final FloorService floorService;

    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    /** GET /api/floors — summary stats (total/occupied/available) for every floor. */
    @GetMapping
    public List<FloorSummaryResponse> listFloors() {
        return floorService.listFloors();
    }

    /** GET /api/floors/{floorId}/availability — available spot counts by type. */
    @GetMapping("/{floorId}/availability")
    public FloorAvailabilityResponse availability(@PathVariable Long floorId) {
        return floorService.getAvailability(floorId);
    }
}
