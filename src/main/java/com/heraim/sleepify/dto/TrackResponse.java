package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Track response")
public record TrackResponse(
        @Schema(description = "Track title") String title,
        @Schema(description = "Artist name") String artist,
        @Schema(description = "Audio URL") String audioUrl,
        @Schema(description = "Duration in seconds") int durationSeconds
) {
}
