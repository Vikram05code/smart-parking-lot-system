package com.smartparking.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * Uniform API response envelope for all endpoints.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API response wrapper")
public class ApiResponse<T> {

    @Schema(description = "Whether the request was successful", example = "true")
    private final boolean success;

    @Schema(description = "HTTP status code", example = "200")
    private final int status;

    @Schema(description = "Human-readable message", example = "Vehicle entry recorded successfully")
    private final String message;

    @Schema(description = "Response payload (null on error)")
    private final T data;

    @Schema(description = "Error details (null on success)")
    private final Object errors;

    @Schema(description = "Response timestamp")
    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    // ---- Factory helpers ------------------------------------------------

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(HttpStatus.CREATED.value())
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(int statusCode, String message, Object errors) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(statusCode)
                .message(message)
                .errors(errors)
                .build();
    }
}
