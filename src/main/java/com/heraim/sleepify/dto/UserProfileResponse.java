package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "User profile response")
public record UserProfileResponse(
        @Schema(description = "User ID") String id,
        @Schema(description = "Email address") String email,
        @Schema(description = "Username") String username,
        @Schema(description = "Target sleep time in HH:mm") String targetSleepTime,
        @Schema(description = "Target wake time in HH:mm") String targetWakeTime,
        @Schema(description = "Whether phone lock is enabled") boolean phoneLockEnabled,
        @Schema(description = "Whether music is enabled") boolean musicEnabled,
        @Schema(description = "Selected playlist ID") String selectedPlaylistId,
        @Schema(description = "Account creation timestamp") LocalDateTime createdAt
) {
}
