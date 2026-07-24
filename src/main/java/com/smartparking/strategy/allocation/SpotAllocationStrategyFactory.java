package com.smartparking.strategy.allocation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpotAllocationStrategyFactory {

    private final FirstAvailableSpotStrategy firstAvailable;

    private final NearestSpotStrategy nearest;

    private final VipSpotStrategy vip;

    private final PreferredFloorSpotStrategy preferredFloor;

    public SpotAllocationStrategy getStrategy(AllocationType type) {

        return switch (type) {

            case FIRST_AVAILABLE -> firstAvailable;

            case NEAREST -> nearest;

            case VIP -> vip;

            case PREFERRED_FLOOR -> preferredFloor;
        };
    }
}
