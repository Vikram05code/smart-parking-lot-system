package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CarFeeStrategy extends AbstractFeeStrategy {

    @Value("${parking.fee.car-per-hour:40.00}")
    private BigDecimal hourlyRate;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.CAR;
    }

    @Override
    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }
}
