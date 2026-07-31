package com.jtg.parkinglot.service.pricing;

import com.jtg.parkinglot.entity.Ticket;

import java.math.BigDecimal;

/**
 * Strategy pattern: the fee-calculation algorithm is decoupled from
 * ParkingService, so the pricing model can be swapped (config-driven,
 * see PricingConfig) without touching entry/exit logic at all.
 */
public interface PricingStrategy {
    BigDecimal calculateFee(Ticket ticket);
}
