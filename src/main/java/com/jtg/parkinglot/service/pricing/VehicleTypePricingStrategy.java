package com.jtg.parkinglot.service.pricing;

import com.jtg.parkinglot.entity.Ticket;
import com.jtg.parkinglot.repository.PricingRuleRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/**
 * Per-vehicle-type hourly rate, looked up from the pricing_rules table
 * (e.g. Trucks cost more per hour than Bikes). Rates can be changed at
 * runtime by updating the table — no redeploy needed.
 *
 * Active when parking.pricing.strategy=vehicleType (see application.yml).
 */
@Component
@ConditionalOnProperty(name = "parking.pricing.strategy", havingValue = "vehicleType")
public class VehicleTypePricingStrategy implements PricingStrategy {

    private final PricingRuleRepository pricingRuleRepository;

    private static final BigDecimal FALLBACK_RATE = BigDecimal.valueOf(20.00);

    public VehicleTypePricingStrategy(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    @Override
    public BigDecimal calculateFee(Ticket ticket) {
        BigDecimal rate = pricingRuleRepository.findByVehicleType(ticket.getVehicle().getVehicleType())
                .map(rule -> rule.getRatePerHour())
                .orElse(FALLBACK_RATE);

        Instant exit = ticket.getExitTime() != null ? ticket.getExitTime() : Instant.now();
        long billableHours = HourlyPricingStrategy.billableHours(ticket.getEntryTime(), exit);

        return rate.multiply(BigDecimal.valueOf(billableHours)).setScale(2, RoundingMode.HALF_UP);
    }
}
