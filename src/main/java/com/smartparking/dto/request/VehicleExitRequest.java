package com.smartparking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for recording a vehicle exit from the parking lot")
public class VehicleExitRequest {

    @NotBlank(message = "Ticket number or license plate is required")
    @Schema(
            description = "Either the ticket number (e.g. TKT-20240101-000001) or the vehicle license plate",
            example = "TKT-20240101-000001",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String ticketNumberOrLicensePlate;
}
