package com.smartparking.strategy.allocation;

import com.smartparking.constants.PagingConstants;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotType;
import com.smartparking.exception.SpotNotAvailableException;
import com.smartparking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VipSpotStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository parkingSpotRepository;

    @Override
    public ParkingSpot allocate(SpotAllocationContext context) {

        if (!context.isVip()) {
            throw new IllegalArgumentException(
                    "VIP allocation requires a VIP customer.");
        }

        return parkingSpotRepository
                .findAvailableBySpotType(
                        SpotType.VIP,
                        context.getVehicleType().getCompatibleSizes(),
                        PagingConstants.FIRST_RESULT)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new SpotNotAvailableException(
                                context.getVehicleType()));
    }
}