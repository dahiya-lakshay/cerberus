package com.jtg.parkinglot.service.pricing;

import com.jtg.parkinglot.entity.Car;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.entity.Ticket;
import com.jtg.parkinglot.entity.Truck;
import com.jtg.parkinglot.entity.PricingRule;
import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.enums.VehicleType;
import com.jtg.parkinglot.repository.PricingRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleTypePricingStrategyTest {

    @Mock
    private PricingRuleRepository pricingRuleRepository;

    @InjectMocks
    private VehicleTypePricingStrategy strategy;

    @Test
    void usesTheRatePersistedForTheVehiclesType() {
        Truck truck = new Truck("DL01TR9999");
        ParkingSpot spot = new ParkingSpot(1, SpotType.LARGE, null);
        Ticket ticket = new Ticket(truck, spot);
        ticket.setEntryTime(Instant.now().minus(2, ChronoUnit.HOURS));
        ticket.setExitTime(Instant.now());

        when(pricingRuleRepository.findByVehicleType(VehicleType.TRUCK))
                .thenReturn(Optional.of(new PricingRule(VehicleType.TRUCK, BigDecimal.valueOf(35.00))));

        BigDecimal fee = strategy.calculateFee(ticket);

        assertThat(fee).isEqualByComparingTo("70.00"); // 2 hours * 35/hr
    }

    @Test
    void fallsBackToDefaultRateWhenNoRuleExistsForTheVehicleType() {
        Car car = new Car("DL01AB1234");
        ParkingSpot spot = new ParkingSpot(1, SpotType.MEDIUM, null);
        Ticket ticket = new Ticket(car, spot);
        ticket.setEntryTime(Instant.now().minus(1, ChronoUnit.HOURS));
        ticket.setExitTime(Instant.now());

        when(pricingRuleRepository.findByVehicleType(VehicleType.CAR))
                .thenReturn(Optional.empty());

        BigDecimal fee = strategy.calculateFee(ticket);

        assertThat(fee).isEqualByComparingTo("20.00"); // fallback rate * 1 hour
    }
}
