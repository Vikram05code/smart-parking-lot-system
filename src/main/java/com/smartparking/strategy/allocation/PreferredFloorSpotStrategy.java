package com.smartparking.strategy.allocation;
import com.smartparking.constants.PagingConstants;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotSize;
import com.smartparking.exception.SpotNotAvailableException;
import com.smartparking.repository.ParkingSpotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PreferredFloorSpotStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository parkingSpotRepository;

    @Override
    public ParkingSpot allocate(SpotAllocationContext context) {

        if (context.getPreferredFloor() == null) {
            throw new IllegalArgumentException("Preferred floor must be provided.");
        }

        List<SpotSize> compatibleSizes =
                context.getVehicleType().getCompatibleSizes();

        return parkingSpotRepository
                .findAvailableOnFloor(
                        context.getPreferredFloor(),
                        compatibleSizes,
                        PagingConstants.FIRST_RESULT)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new SpotNotAvailableException(
                                context.getVehicleType()));
    }
}