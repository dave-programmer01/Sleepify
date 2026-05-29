package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Request to log a completed sleep session")
public record LogSessionRequest(
        @Schema(description = "Actual sleep time", example = "2024-01-15T23:10:00")
        @NotNull(message = "actualSleepTime cannot be null")
        LocalDateTime actualSleepTime,

        @Schema(description = "Actual wake time", example = "2024-01-16T06:45:00")
        @NotNull(message = "actualWakeTime cannot be null")
        LocalDateTime actualWakeTime,

        @Schema(description = "Sleep quality score from 1 to 10", example = "8")
        @Min(value = 1, message = "sleepQualityScore must be at least 1")
        @Max(value = 10, message = "sleepQualityScore must be at most 10")
        int sleepQualityScore,

        @Schema(description = "Whether phone was locked") boolean phoneLocked,
        @Schema(description = "Whether music played") boolean musicPlayed,
        @Schema(description = "Optional notes", example = "Fell asleep faster than usual") String notes
) {
}
