package com.jtg.parkinglot.service;

import com.jtg.parkinglot.dto.ExitResponse;
import com.jtg.parkinglot.dto.TicketResponse;
import com.jtg.parkinglot.dto.VehicleEntryRequest;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.entity.Ticket;
import com.jtg.parkinglot.entity.Vehicle;
import com.jtg.parkinglot.enums.TicketStatus;
import com.jtg.parkinglot.exception.ResourceNotFoundException;
import com.jtg.parkinglot.exception.TicketAlreadyClosedException;
import com.jtg.parkinglot.exception.VehicleAlreadyParkedException;
import com.jtg.parkinglot.repository.TicketRepository;
import com.jtg.parkinglot.repository.VehicleRepository;
import com.jtg.parkinglot.service.pricing.HourlyPricingStrategy;
import com.jtg.parkinglot.service.pricing.PricingStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Orchestrates vehicle entry and exit. Deliberately thin: it delegates
 * "which spot" to SpotAssignmentService, "which vehicle subclass" to
 * VehicleFactory, and "how much to charge" to whichever PricingStrategy
 * bean is active — each of those concerns is independently testable.
 */
@Service
public class ParkingService {

    private final VehicleRepository vehicleRepository;
    private final TicketRepository ticketRepository;
    private final SpotAssignmentService spotAssignmentService;
    private final VehicleFactory vehicleFactory;
    private final PricingStrategy pricingStrategy;

    public ParkingService(VehicleRepository vehicleRepository,
                           TicketRepository ticketRepository,
                           SpotAssignmentService spotAssignmentService,
                           VehicleFactory vehicleFactory,
                           PricingStrategy pricingStrategy) {
        this.vehicleRepository = vehicleRepository;
        this.ticketRepository = ticketRepository;
        this.spotAssignmentService = spotAssignmentService;
        this.vehicleFactory = vehicleFactory;
        this.pricingStrategy = pricingStrategy;
    }

    @Transactional
    public TicketResponse enter(VehicleEntryRequest request) {
        Vehicle vehicle = vehicleRepository.findByPlateNumber(request.getPlateNumber())
                .orElseGet(() -> vehicleRepository.save(
                        vehicleFactory.create(request.getVehicleType(), request.getPlateNumber())));

        ticketRepository.findByVehicleIdAndStatus(vehicle.getId(), TicketStatus.ACTIVE)
                .ifPresent(t -> {
                    throw new VehicleAlreadyParkedException(
                            "Vehicle " + vehicle.getPlateNumber() + " already has an active ticket (#" + t.getId() + ")");
                });

        ParkingSpot spot = spotAssignmentService.assignSpotFor(vehicle);

        Ticket ticket = new Ticket(vehicle, spot);
        ticket = ticketRepository.save(ticket);

        return new TicketResponse(
                ticket.getId(),
                vehicle.getPlateNumber(),
                vehicle.getVehicleType().name(),
                spot.getId(),
                spot.getSpotNumber(),
                spot.getFloor().getFloorNumber(),
                spot.getSpotType().name(),
                ticket.getEntryTime()
        );
    }

    @Transactional
    public ExitResponse exit(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketId));

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new TicketAlreadyClosedException("Ticket " + ticketId + " is already closed");
        }

        Instant exitTime = Instant.now();
        // Temporarily set exit time on the entity before invoking the
        // strategy so fee calculation and the persisted exitTime agree.
        ticket.setExitTime(exitTime);
        BigDecimal fee = pricingStrategy.calculateFee(ticket);
        ticket.closeWithFee(fee);

        spotAssignmentService.releaseSpot(ticket.getSpot());
        ticketRepository.save(ticket);

        long billableHours = HourlyPricingStrategy.billableHours(ticket.getEntryTime(), exitTime);

        return new ExitResponse(
                ticket.getId(),
                ticket.getVehicle().getPlateNumber(),
                ticket.getEntryTime(),
                ticket.getExitTime(),
                billableHours,
                fee
        );
    }
}
