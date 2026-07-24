package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;

import java.math.BigDecimal;

/**
 * Strategy interface for parking fee calculation.
 * Implement a new class to support additional vehicle types or pricing tiers.
 */
public interface FeeStrategy {

    /** Returns the vehicle type this strategy handles. */
    VehicleType getVehicleType();

    /** Hourly rate in INR for this vehicle type. */
    BigDecimal getHourlyRate();

    /**
     * Calculates the fee for the given number of actual parking minutes.
     * Minimum charge is 1 hour; partial hours are rounded up (ceiling).
     *
     * @param durationMinutes actual time parked in minutes
     * @return fee in INR, rounded to 2 decimal places
     */
    BigDecimal calculateFee(long durationMinutes);
}
