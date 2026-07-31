package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tickets", indexes = {
        @Index(name = "idx_ticket_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "spot_id", nullable = false)
    private ParkingSpot spot;

    @Column(name = "entry_time", nullable = false)
    private Instant entryTime;

    @Column(name = "exit_time")
    private Instant exitTime;

    @Column(name = "fee", precision = 10, scale = 2)
    private BigDecimal fee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TicketStatus status = TicketStatus.ACTIVE;

    public Ticket(Vehicle vehicle, ParkingSpot spot) {
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = Instant.now();
        this.status = TicketStatus.ACTIVE;
    }

    /**
     * Closes the ticket with a pre-computed fee. Callers must set
     * exitTime BEFORE computing the fee (see ParkingService#exit) and
     * pass that same instant through — this method deliberately does NOT
     * re-stamp exitTime itself, otherwise the persisted exitTime could
     * end up a few milliseconds later than the instant actually used to
     * compute the fee.
     */
    public void closeWithFee(BigDecimal fee) {
        this.fee = fee;
        this.status = TicketStatus.CLOSED;
    }
}
