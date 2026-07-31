package com.jtg.parkinglot.service;

import com.jtg.parkinglot.entity.Car;
import com.jtg.parkinglot.entity.ParkingSpot;
import com.jtg.parkinglot.entity.Truck;
import com.jtg.parkinglot.entity.Vehicle;
import com.jtg.parkinglot.enums.SpotType;
import com.jtg.parkinglot.exception.LotFullException;
import com.jtg.parkinglot.repository.ParkingSpotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpotAssignmentServiceTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @InjectMocks
    private SpotAssignmentService spotAssignmentService;

    private ParkingSpot mediumSpot;
    private ParkingSpot largeSpot;

    @BeforeEach
    void setUp() {
        mediumSpot = new ParkingSpot(4, SpotType.MEDIUM, null);
        largeSpot = new ParkingSpot(7, SpotType.LARGE, null);

        // save() just returns whatever it's given, like a real repository would
        when(parkingSpotRepository.save(any(ParkingSpot.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void assignsExactSizeMatchWhenAvailable() {
        Vehicle car = new Car("DL01AB1234");
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.MEDIUM))
                .thenReturn(Optional.of(mediumSpot));

        ParkingSpot assigned = spotAssignmentService.assignSpotFor(car);

        assertThat(assigned.getSpotType()).isEqualTo(SpotType.MEDIUM);
        assertThat(assigned.isOccupied()).isTrue();
        verify(parkingSpotRepository, never()).findFirstAvailableSpotOfExactType(SpotType.LARGE);
    }

    @Test
    void fallsBackToNextLargerSizeWhenExactSizeUnavailable() {
        Vehicle car = new Car("DL01AB1234");
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.MEDIUM))
                .thenReturn(Optional.empty());
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.LARGE))
                .thenReturn(Optional.of(largeSpot));

        ParkingSpot assigned = spotAssignmentService.assignSpotFor(car);

        assertThat(assigned.getSpotType()).isEqualTo(SpotType.LARGE);
        assertThat(assigned.isOccupied()).isTrue();
    }

    @Test
    void neverOffersASmallerSpotThanRequired() {
        // A Truck (LARGE) should never be considered for SMALL/MEDIUM spots,
        // even if this service is (incorrectly) asked to check them.
        Vehicle truck = new Truck("DL01TR9999");
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.LARGE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> spotAssignmentService.assignSpotFor(truck))
                .isInstanceOf(LotFullException.class);

        verify(parkingSpotRepository, never()).findFirstAvailableSpotOfExactType(SpotType.SMALL);
        verify(parkingSpotRepository, never()).findFirstAvailableSpotOfExactType(SpotType.MEDIUM);
    }

    @Test
    void throwsLotFullExceptionWhenNoSpotOfAnyEligibleSizeIsFree() {
        Vehicle car = new Car("DL01AB1234");
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.MEDIUM))
                .thenReturn(Optional.empty());
        when(parkingSpotRepository.findFirstAvailableSpotOfExactType(SpotType.LARGE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> spotAssignmentService.assignSpotFor(car))
                .isInstanceOf(LotFullException.class)
                .hasMessageContaining("DL01AB1234");
    }
}
