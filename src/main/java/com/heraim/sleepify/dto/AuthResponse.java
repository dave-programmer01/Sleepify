package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response containing JWT tokens")
public record AuthResponse(
        @Schema(description = "Short-lived access token (15 min)") String accessToken,
        @Schema(description = "Long-lived refresh token (7 days)") String refreshToken,
        @Schema(description = "Access token expiry in seconds", example = "900") long expiresIn
) {
}
