package com.smartparking.strategy.allocation;

import com.smartparking.enums.VehicleType;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpotAllocationContext {

    private VehicleType vehicleType;

    @Builder.Default
    private AllocationType allocationType = AllocationType.NEAREST;

    @Builder.Default
    private boolean vip = false;

    private Integer preferredFloor;
}