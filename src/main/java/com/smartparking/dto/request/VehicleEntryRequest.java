package com.smartparking.dto.request;

import com.smartparking.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for recording a vehicle entry into the parking lot")
public class VehicleEntryRequest {

    @NotBlank(message = "License plate is required")
    @Size(min = 1, max = 20, message = "License plate must be between 1 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "License plate must contain only uppercase letters, digits, and hyphens")
    @Schema(description = "Vehicle license plate number", example = "MH-01-AB-1234", requiredMode = Schema.RequiredMode.REQUIRED)
    private String licensePlate;

    @NotNull(message = "Vehicle type is required")
    @Schema(description = "Type of vehicle", example = "CAR", allowableValues = {"MOTORCYCLE", "CAR", "BUS"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private VehicleType vehicleType;

    @Size(max = 200, message = "Owner name must not exceed 200 characters")
    @Schema(description = "Name of the vehicle owner (optional)", example = "John Doe")
    private String ownerName;
}
