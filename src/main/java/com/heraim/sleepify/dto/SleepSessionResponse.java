package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Sleep session response")
public record SleepSessionResponse(
        @Schema(description = "Session ID") String id,
        @Schema(description = "User ID") String userId,
        @Schema(description = "Scheduled sleep time") LocalDateTime scheduledSleepTime,
        @Schema(description = "Actual sleep time") LocalDateTime actualSleepTime,
        @Schema(description = "Actual wake time") LocalDateTime actualWakeTime,
        @Schema(description = "Sleep quality score 1-10") int sleepQualityScore,
        @Schema(description = "Duration in minutes") int durationMinutes,
        @Schema(description = "Sleep debt in minutes") long sleepDebtMinutes,
        @Schema(description = "Whether phone was locked") boolean phoneLocked,
        @Schema(description = "Whether music played") boolean musicPlayed,
        @Schema(description = "Optional notes") String notes,
        @Schema(description = "Creation timestamp") LocalDateTime createdAt
) {
}
