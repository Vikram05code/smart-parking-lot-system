package com.smartparking.controller;

import com.smartparking.dto.request.VehicleEntryRequest;
import com.smartparking.dto.request.VehicleExitRequest;
import com.smartparking.dto.response.ApiResponse;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.VehicleEntryResponse;
import com.smartparking.dto.response.VehicleExitResponse;
import com.smartparking.service.ParkingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parking")
@RequiredArgsConstructor
@Tag(name = "Parking Operations", description = "Vehicle entry, exit and fee management")
public class ParkingController {

    private final ParkingService parkingService;

    @Operation(
            summary = "Record vehicle entry",
            description = "Allocates the best available parking spot for the vehicle type and issues a ticket. "
                    + "Uses pessimistic DB locking to prevent concurrent double-allocation."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Vehicle entered and ticket issued"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "No spot available or vehicle already parked")
    })
    @PostMapping("/entry")
    public ResponseEntity<ApiResponse<VehicleEntryResponse>> entry(
            @Valid @RequestBody VehicleEntryRequest request) {
        VehicleEntryResponse response = parkingService.recordEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response, "Vehicle entered successfully. Ticket issued."));
    }

    @Operation(
            summary = "Record vehicle exit",
            description = "Calculates the parking fee, releases the spot, and closes the ticket. "
                    + "Accepts either the ticket number (TKT-...) or the vehicle license plate."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vehicle exited and fee calculated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No active ticket found")
    })
    @PostMapping("/exit")
    public ResponseEntity<ApiResponse<VehicleExitResponse>> exit(
            @Valid @RequestBody VehicleExitRequest request) {
        VehicleExitResponse response = parkingService.recordExit(request);
        return ResponseEntity.ok(ApiResponse.success(response,
                String.format("Vehicle exited. Total fee: ₹%.2f", response.getTotalFee())));
    }

    @Operation(
            summary = "Get real-time availability",
            description = "Returns current spot availability broken down by size (SMALL/MEDIUM/LARGE) with occupancy percentage."
    )
    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<AvailabilityResponse>> availability() {
        return ResponseEntity.ok(ApiResponse.success(
                parkingService.getAvailability(), "Availability fetched successfully"));
    }
}
