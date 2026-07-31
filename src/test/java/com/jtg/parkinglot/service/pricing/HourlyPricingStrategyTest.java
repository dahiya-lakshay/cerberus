package com.jtg.parkinglot.service.pricing;

import com.jtg.parkinglot.entity.Car;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.entity.Ticket;
import com.jtg.parkinglot.enums.SpotType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class HourlyPricingStrategyTest {

    private final HourlyPricingStrategy strategy = new HourlyPricingStrategy();

    private Ticket ticketSpanning(long minutes) {
        Car car = new Car("DL01AB1234");
        ParkingSpot spot = new ParkingSpot(1, SpotType.MEDIUM, null);
        Ticket ticket = new Ticket(car, spot);
        Instant entry = Instant.now().minus(minutes, ChronoUnit.MINUTES);
        ticket.setEntryTime(entry);
        ticket.setExitTime(Instant.now());
        return ticket;
    }

    @Test
    void chargesExactlyOneHourRateForOneHourStay() {
        ReflectionTestUtils.setField(strategy, "hourlyRate", BigDecimal.valueOf(20.00));
        Ticket ticket = ticketSpanning(60);

        BigDecimal fee = strategy.calculateFee(ticket);

        assertThat(fee).isEqualByComparingTo("20.00");
    }

    @Test
    void roundsUpAnyPartialHourToAFullHour() {
        ReflectionTestUtils.setField(strategy, "hourlyRate", BigDecimal.valueOf(20.00));
        Ticket ticket = ticketSpanning(61); // 1hr 1min -> billed as 2 hours

        BigDecimal fee = strategy.calculateFee(ticket);

        assertThat(fee).isEqualByComparingTo("40.00");
    }

    @Test
    void chargesMinimumOneHourEvenForAVeryShortStay() {
        ReflectionTestUtils.setField(strategy, "hourlyRate", BigDecimal.valueOf(20.00));
        Ticket ticket = ticketSpanning(2); // 2 minutes

        BigDecimal fee = strategy.calculateFee(ticket);

        assertThat(fee).isEqualByComparingTo("20.00");
    }

    @Test
    void billableHoursHelperRoundsUpCorrectly() {
        Instant entry = Instant.parse("2026-01-01T10:00:00Z");
        Instant exit = Instant.parse("2026-01-01T12:30:00Z"); // 2.5 hours

        long hours = HourlyPricingStrategy.billableHours(entry, exit);

        assertThat(hours).isEqualTo(3);
    }
}
