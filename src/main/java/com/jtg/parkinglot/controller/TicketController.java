package com.jtg.parkinglot.controller;

import com.jtg.parkinglot.dto.ExitResponse;
import com.jtg.parkinglot.service.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final ParkingService parkingService;

    public TicketController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    /**
     * POST /api/tickets/{ticketId}/exit
     * 200 OK — ticket closed, fee computed, spot freed.
     * 404 Not Found — no such ticket.
     * 400 Bad Request — ticket already closed.
     */
    @PostMapping("/{ticketId}/exit")
    public ResponseEntity<ExitResponse> exit(@PathVariable Long ticketId) {
        ExitResponse response = parkingService.exit(ticketId);
        return ResponseEntity.ok(response);
    }
}
