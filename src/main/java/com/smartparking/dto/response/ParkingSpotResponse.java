package com.smartparking.dto.response;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Details of a parking spot")
public class ParkingSpotResponse {

    @Schema(description = "Spot database ID", example = "101")
    private Long id;

    @Schema(description = "Spot number / label", example = "A-001")
    private String spotNumber;

    @Schema(description = "Spot size category", example = "MEDIUM")
    private SpotSize spotSize;

    @Schema(description = "Current status of the spot", example = "AVAILABLE")
    private SpotStatus status;

    @Schema(description = "Floor number", example = "1")
    private int floorNumber;

    @Schema(description = "Floor label", example = "Floor 1")
    private String floorLabel;
}
