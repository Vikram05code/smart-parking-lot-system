package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MotorcycleFeeStrategy extends AbstractFeeStrategy {

    @Value("${parking.fee.motorcycle-per-hour:20.00}")
    private BigDecimal hourlyRate;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.MOTORCYCLE;
    }

    @Override
    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }
}
