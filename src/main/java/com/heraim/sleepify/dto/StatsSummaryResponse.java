package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Aggregated sleep statistics summary")
public record StatsSummaryResponse(
        @Schema(description = "Total number of sessions") long totalSessions,
        @Schema(description = "Average sleep duration in minutes") double averageSleepDurationMinutes,
        @Schema(description = "Average quality score") double averageQualityScore,
        @Schema(description = "Total sleep debt in minutes") long totalSleepDebtMinutes,
        @Schema(description = "Best sleep quality score") int bestSleepScore,
        @Schema(description = "Worst sleep quality score") int worstSleepScore,
        @Schema(description = "Consistency score percentage") double consistencyScore
) {
}
