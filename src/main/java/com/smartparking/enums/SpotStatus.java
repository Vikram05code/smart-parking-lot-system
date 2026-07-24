package com.smartparking.enums;

/**
 * Operational status of a parking spot.
 */
public enum SpotStatus {
    /** Spot is free and can accept a vehicle */
    AVAILABLE,
    /** Spot is currently occupied by a vehicle */
    OCCUPIED,
    /** Spot is temporarily out of service (maintenance, cleaning, etc.) */
    MAINTENANCE
}
