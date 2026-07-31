package com.jtg.parkinglot.repository;

import com.jtg.parkinglot.entity.PricingRule;
import com.jtg.parkinglot.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {
    Optional<PricingRule> findByVehicleType(VehicleType vehicleType);
}
