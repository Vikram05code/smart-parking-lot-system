package com.smartparking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a vehicle tries to enter but already has an active parking ticket.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class VehicleAlreadyParkedException extends SmartParkingException {

    public VehicleAlreadyParkedException(String licensePlate, String ticketNumber) {
        super(String.format(
                "Vehicle '%s' is already parked. Active ticket: %s",
                licensePlate, ticketNumber));
    }
}
