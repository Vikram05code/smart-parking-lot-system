package com.smartparking.enums;

import com.smartparking.enums.SpotSize;

import java.util.List;

/**
 * Types of vehicles supported by the parking system.
 * Each vehicle type maps to one or more compatible spot sizes.
 */
public enum VehicleType {

    MOTORCYCLE("Motorcycle", List.of(SpotSize.SMALL, SpotSize.MEDIUM)),
    CAR("Car", List.of(SpotSize.MEDIUM, SpotSize.LARGE)),
    BUS("Bus", List.of(SpotSize.LARGE));

    private final String displayName;
    private final List<SpotSize> compatibleSizes;

    VehicleType(String displayName, List<SpotSize> compatibleSizes) {
        this.displayName = displayName;
        this.compatibleSizes = List.copyOf(compatibleSizes);
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<SpotSize> getCompatibleSizes() {
        return compatibleSizes;
    }

    public SpotSize getPreferredSize() {
        return compatibleSizes.getFirst();
    }
}