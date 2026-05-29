package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Sleep schedule update request")
public record ScheduleRequest(
        @Schema(description = "Target sleep time in HH:mm format", example = "22:30")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "targetSleepTime must match HH:mm format")
        String targetSleepTime,

        @Schema(description = "Target wake time in HH:mm format", example = "06:30")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "targetWakeTime must match HH:mm format")
        String targetWakeTime,

        @Schema(description = "Whether phone lock is enabled") boolean phoneLockEnabled,
        @Schema(description = "Whether music is enabled") boolean musicEnabled,
        @Schema(description = "Selected playlist ID") String selectedPlaylistId
) {
}
