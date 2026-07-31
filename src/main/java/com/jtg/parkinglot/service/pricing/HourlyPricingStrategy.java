package com.jtg.parkinglot.service.pricing;

import com.jtg.parkinglot.entity.Ticket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

/**
 * Flat rate per hour, regardless of vehicle type. Any partial hour is
 * billed as a full hour (standard parking-lot billing convention).
 *
 * Active when parking.pricing.strategy=hourly (see application.yml).
 */
@Component
@ConditionalOnProperty(name = "parking.pricing.strategy", havingValue = "hourly", matchIfMissing = true)
public class HourlyPricingStrategy implements PricingStrategy {

    @Value("${parking.pricing.hourly-rate:20.00}")
    private BigDecimal hourlyRate;

    @Override
    public BigDecimal calculateFee(Ticket ticket) {
        long billableHours = billableHours(ticket.getEntryTime(), ticket.getExitTime() != null ? ticket.getExitTime() : Instant.now());
        return hourlyRate.multiply(BigDecimal.valueOf(billableHours)).setScale(2, RoundingMode.HALF_UP);
    }

    static long billableHours(Instant entry, Instant exit) {
        long minutes = Duration.between(entry, exit).toMinutes();
        if (minutes <= 0) {
            return 1; // minimum 1 hour charge
        }
        return (long) Math.ceil(minutes / 60.0);
    }
}
