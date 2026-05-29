package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sleep streak response")
public record StreakResponse(
        @Schema(description = "Current consecutive streak") int currentStreak,
        @Schema(description = "Longest streak ever") int longestStreak
) {
}
