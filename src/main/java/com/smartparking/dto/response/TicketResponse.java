package com.smartparking.dto.response;

import com.smartparking.enums.TicketStatus;
import com.smartparking.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Parking ticket details")
public class TicketResponse {

    @Schema(description = "Ticket database ID", example = "1")
    private Long id;

    @Schema(description = "Unique ticket number", example = "TKT-20240101-000001")
    private String ticketNumber;

    @Schema(description = "Vehicle license plate", example = "MH-01-AB-1234")
    private String licensePlate;

    @Schema(description = "Vehicle type", example = "CAR")
    private VehicleType vehicleType;

    @Schema(description = "Owner name", example = "Vikram Sharma")
    private String ownerName;

    @Schema(description = "Floor number", example = "1")
    private int floorNumber;

    @Schema(description = "Spot number", example = "A-001")
    private String spotNumber;

    @Schema(description = "Spot size", example = "MEDIUM")
    private String spotSize;

    @Schema(description = "Entry time")
    private LocalDateTime entryTime;

    @Schema(description = "Exit time (null if still parked)")
    private LocalDateTime exitTime;

    @Schema(description = "Duration in minutes (null if still parked)")
    private Long durationMinutes;

    @Schema(description = "Total fee in INR (null if still parked)")
    private BigDecimal fee;

    @Schema(description = "Ticket status", example = "ACTIVE")
    private TicketStatus status;
}
