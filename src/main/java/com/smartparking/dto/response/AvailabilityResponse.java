package com.smartparking.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@Schema(description = "Real-time parking lot availability overview")
public class AvailabilityResponse {

    @Schema(description = "Total spots by size category", example = "{\"SMALL\": 100, \"MEDIUM\": 150, \"LARGE\": 50}")
    private Map<String, Long> totalBySize;

    @Schema(description = "Available spots by size category", example = "{\"SMALL\": 45, \"MEDIUM\": 80, \"LARGE\": 12}")
    private Map<String, Long> availableBySize;

    @Schema(description = "Occupied spots by size category", example = "{\"SMALL\": 50, \"MEDIUM\": 65, \"LARGE\": 38}")
    private Map<String, Long> occupiedBySize;

    @Schema(description = "Total spot count across all sizes", example = "300")
    private long totalSpots;

    @Schema(description = "Total available spots", example = "137")
    private long totalAvailable;

    @Schema(description = "Total occupied spots", example = "153")
    private long totalOccupied;

    @Schema(description = "Overall occupancy percentage (0-100)", example = "51.0")
    private double occupancyPercentage;
}
