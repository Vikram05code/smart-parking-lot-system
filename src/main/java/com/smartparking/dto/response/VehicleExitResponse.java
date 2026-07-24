package com.smartparking.dto.response;

import com.smartparking.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Response after a vehicle exits the parking lot, including fee breakdown")
public class VehicleExitResponse {

    @Schema(description = "Ticket number", example = "TKT-20240101-000001")
    private String ticketNumber;

    @Schema(description = "Vehicle license plate", example = "MH-01-AB-1234")
    private String licensePlate;

    @Schema(description = "Vehicle type", example = "CAR")
    private VehicleType vehicleType;

    @Schema(description = "Floor number of the vacated spot", example = "1")
    private int floorNumber;

    @Schema(description = "Spot number that was occupied", example = "A-001")
    private String spotNumber;

    @Schema(description = "Entry timestamp", example = "2024-01-01T09:00:00")
    private LocalDateTime entryTime;

    @Schema(description = "Exit timestamp", example = "2024-01-01T11:30:00")
    private LocalDateTime exitTime;

    @Schema(description = "Actual parking duration in minutes", example = "150")
    private long durationMinutes;

    @Schema(description = "Billed duration in hours (minimum 1, partial hours rounded up)", example = "3")
    private long billedHours;

    @Schema(description = "Hourly rate applied in INR", example = "40.00")
    private BigDecimal hourlyRate;

    @Schema(description = "Total fee charged in INR", example = "120.00")
    private BigDecimal totalFee;
}
