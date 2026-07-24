package com.smartparking.strategy.allocation;

import com.smartparking.entity.ParkingSpot;

public interface SpotAllocationStrategy {

    ParkingSpot allocate(SpotAllocationContext context);

}
