package com.jtg.parkinglot.entity;

import com.jtg.parkinglot.enums.VehicleType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Backs VehicleTypePricingStrategy: a per-vehicle-type hourly rate that
 * can be tuned at runtime without a redeploy (e.g. via an admin endpoint
 * or a DB update), unlike HourlyPricingStrategy's flat config-file rate.
 */
@Entity
@Table(name = "pricing_rules")
@Getter
@Setter
@NoArgsConstructor
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, unique = true, length = 20)
    private VehicleType vehicleType;

    @Column(name = "rate_per_hour", nullable = false, precision = 10, scale = 2)
    private BigDecimal ratePerHour;

    public PricingRule(VehicleType vehicleType, BigDecimal ratePerHour) {
        this.vehicleType = vehicleType;
        this.ratePerHour = ratePerHour;
    }
}
