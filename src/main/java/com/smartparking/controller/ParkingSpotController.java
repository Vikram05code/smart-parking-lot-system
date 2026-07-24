package com.smartparking.controller;

import com.smartparking.dto.response.ApiResponse;
import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.enums.SpotStatus;
import com.smartparking.service.SpotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/spots")
@RequiredArgsConstructor
@Tag(name = "Parking Spots", description = "Real-time spot availability and management")
public class ParkingSpotController {

    private final SpotService spotService;

    @Operation(summary = "List all parking spots (paginated)")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ParkingSpotResponse>>> getAllSpots(
            @ParameterObject
            @PageableDefault(size = 50, sort = "spotNumber", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(spotService.getAllSpots(pageable), "Spots fetched successfully"));
    }

    @Operation(summary = "List spots by floor number")
    @GetMapping("/floor/{floorNumber}")
    public ResponseEntity<ApiResponse<List<ParkingSpotResponse>>> getByFloor(
            @Parameter(description = "Floor number (1-based)", example = "1")
            @PathVariable int floorNumber) {
        return ResponseEntity.ok(
                ApiResponse.success(spotService.getSpotsByFloor(floorNumber),
                        "Spots for floor " + floorNumber + " fetched successfully"));
    }

    @Operation(summary = "List spots by status")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ParkingSpotResponse>>> getByStatus(
            @Parameter(description = "Spot status filter", example = "AVAILABLE")
            @PathVariable SpotStatus status) {
        return ResponseEntity.ok(
                ApiResponse.success(spotService.getSpotsByStatus(status),
                        "Spots with status " + status + " fetched successfully"));
    }
}
