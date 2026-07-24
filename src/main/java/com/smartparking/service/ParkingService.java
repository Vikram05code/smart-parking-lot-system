package com.smartparking.service;

import com.smartparking.dto.request.VehicleEntryRequest;
import com.smartparking.dto.request.VehicleExitRequest;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.VehicleEntryResponse;
import com.smartparking.dto.response.VehicleExitResponse;

/**
 * Core parking operations: entry, exit, and availability queries.
 */
public interface ParkingService {

    /**
     * Records a vehicle entry: finds a spot, creates a ticket, marks the spot occupied.
     *
     * @param request entry details (license plate, vehicle type, owner name)
     * @return ticket and assigned spot details
     */
    VehicleEntryResponse recordEntry(VehicleEntryRequest request);

    /**
     * Records a vehicle exit: calculates the fee, releases the spot, closes the ticket.
     *
     * @param request ticket number or license plate
     * @return fee and duration details
     */
    VehicleExitResponse recordExit(VehicleExitRequest request);

    /**
     * Returns real-time availability across all spot sizes.
     */
    AvailabilityResponse getAvailability();
}
