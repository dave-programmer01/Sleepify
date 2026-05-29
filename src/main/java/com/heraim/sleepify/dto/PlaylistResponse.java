package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Playlist response")
public record PlaylistResponse(
        @Schema(description = "Playlist ID") String id,
        @Schema(description = "Playlist name") String name,
        @Schema(description = "Description") String description,
        @Schema(description = "Cover image URL") String coverImageUrl,
        @Schema(description = "Tracks in this playlist") List<TrackResponse> tracks,
        @Schema(description = "Whether this is a default playlist") boolean isDefault
) {
}
