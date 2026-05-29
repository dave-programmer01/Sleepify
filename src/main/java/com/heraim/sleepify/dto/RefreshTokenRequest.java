package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token request payload")
public record RefreshTokenRequest(
        @Schema(description = "The refresh token") @NotBlank(message = "Refresh token cannot be blank") String refreshToken
) {
}
