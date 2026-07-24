package com.smartparking.exception;

import com.smartparking.enums.VehicleType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when no suitable parking spot is available for a vehicle type.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class SpotNotAvailableException extends SmartParkingException {

    public SpotNotAvailableException(VehicleType vehicleType) {
        super(String.format(
                "No available parking spot for vehicle type '%s'. Lot is full for this category.",
                vehicleType.getDisplayName()));
    }
}
