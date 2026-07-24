package com.smartparking.dto.response;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Response after a vehicle successfully enters the parking lot")
public class VehicleEntryResponse {

    @Schema(description = "Unique ticket identifier", example = "TKT-20240101-000001")
    private String ticketNumber;

    @Schema(description = "Vehicle license plate", example = "MH-01-AB-1234")
    private String licensePlate;

    @Schema(description = "Vehicle type", example = "CAR")
    private VehicleType vehicleType;

    @Schema(description = "Assigned floor number", example = "1")
    private int floorNumber;

    @Schema(description = "Human-readable floor label", example = "Floor 1")
    private String floorLabel;

    @Schema(description = "Assigned spot number", example = "A-001")
    private String spotNumber;

    @Schema(description = "Size of the allocated spot", example = "MEDIUM")
    private SpotSize spotSize;

    @Schema(description = "Timestamp when the vehicle entered", example = "2024-01-01T09:00:00")
    private LocalDateTime entryTime;

    @Schema(description = "Applicable hourly rate in INR", example = "40.00")
    private String hourlyRate;
}
