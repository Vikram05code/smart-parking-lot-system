package com.smartparking.strategy.allocation;

import com.smartparking.constants.PagingConstants;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotSize;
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
public class NearestSpotStrategy implements SpotAllocationStrategy {

    private final ParkingSpotRepository repository;

    @Override
    public ParkingSpot allocate(SpotAllocationContext context) {

        for (SpotSize size : context.getVehicleType().getCompatibleSizes()) {

            List<ParkingSpot> spots =
                    repository.findFirstAvailable(
                            List.of(size),
                            PagingConstants.FIRST_RESULT);

            if (!spots.isEmpty()) {
                return spots.get(0);
            }
        }

        throw new SpotNotAvailableException(context.getVehicleType());
    }
}
