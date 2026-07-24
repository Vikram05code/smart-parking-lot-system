package com.smartparking.strategy.fee;

import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Base implementation with shared ceiling-hour billing logic.
 */
public abstract class AbstractFeeStrategy implements FeeStrategy {

    @Value("${parking.fee.minimum-hours:1}")
    protected int minimumHours;

    @Override
    public BigDecimal calculateFee(long durationMinutes) {
        // Convert minutes → ceiling hours, with a configured minimum
        long billedHours = Math.max(minimumHours, ceilHours(durationMinutes));
        return getHourlyRate()
                .multiply(BigDecimal.valueOf(billedHours))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Computes the billed hours (same logic accessible to callers).
     */
    public long getBilledHours(long durationMinutes) {
        return Math.max(minimumHours, ceilHours(durationMinutes));
    }

    private long ceilHours(long minutes) {
        return (minutes + 59) / 60; // integer ceiling division
    }
}
