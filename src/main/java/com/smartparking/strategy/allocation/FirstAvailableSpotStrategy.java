package com.smartparking.strategy.allocation;

import com.smartparking.constants.PagingConstants;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotSize;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.SpotNotAvailableException;
import com.smartparking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FirstAvailableSpotStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository parkingSpotRepository;

    @Override
    public ParkingSpot allocate(SpotAllocationContext context) {

        log.debug("Allocating parking spot for vehicle type: {}", context.getVehicleType());

        // Try compatible spot sizes in preference order
        for (SpotSize preferredSize : context.getVehicleType().getCompatibleSizes()) {

            List<ParkingSpot> availableSpots =
                    parkingSpotRepository.findFirstAvailable(
                            List.of(preferredSize),
                            PagingConstants.FIRST_RESULT);

            if (!availableSpots.isEmpty()) {

                ParkingSpot allocatedSpot = availableSpots.get(0);

                log.info(
                        "Allocated spot {} on floor {} for vehicle type {}",
                        allocatedSpot.getSpotNumber(),
                        allocatedSpot.getFloor().getFloorNumber(),
                        context.getVehicleType()
                );

                return allocatedSpot;
            }
        }

        log.warn("No parking spot available for vehicle type {}", context.getVehicleType());

        throw new SpotNotAvailableException(context.getVehicleType());
    }

}