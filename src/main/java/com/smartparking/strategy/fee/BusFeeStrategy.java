package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BusFeeStrategy extends AbstractFeeStrategy {

    @Value("${parking.fee.bus-per-hour:80.00}")
    private BigDecimal hourlyRate;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.BUS;
    }

    @Override
    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }
}
