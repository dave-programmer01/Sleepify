package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Generic API response envelope")
public record ApiResponse<T>(
        @Schema(description = "Whether the operation succeeded") boolean success,
        @Schema(description = "Response payload") T data,
        @Schema(description = "Human-readable message") String message
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "Success");
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }
}
