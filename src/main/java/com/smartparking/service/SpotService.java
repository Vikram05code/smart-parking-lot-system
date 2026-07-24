package com.smartparking.service;

import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.enums.SpotStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Read-only and management operations on individual parking spots.
 */
public interface SpotService {

    Page<ParkingSpotResponse> getAllSpots(Pageable pageable);

    List<ParkingSpotResponse> getSpotsByFloor(int floorNumber);

    List<ParkingSpotResponse> getSpotsByStatus(SpotStatus status);
}
