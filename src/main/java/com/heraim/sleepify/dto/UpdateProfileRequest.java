package com.heraim.sleepify.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Update user profile request")
public record UpdateProfileRequest(
        @Schema(description = "New username") @Size(min = 3, max = 30) String username
) {
}
