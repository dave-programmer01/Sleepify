package com.heraim.sleepify.controller;

import com.heraim.sleepify.dto.ApiResponse;
import com.heraim.sleepify.dto.ScheduleRequest;
import com.heraim.sleepify.dto.UserProfileResponse;
import com.heraim.sleepify.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Schedule", description = "Sleep schedule endpoints")
@RestController
@RequestMapping("/api/v1/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @Operation(summary = "Get current user's sleep schedule settings")
    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> getSchedule(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserProfileResponse schedule = scheduleService.getSchedule(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(schedule));
    }

    @Operation(summary = "Set or update sleep schedule")
    @PutMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateSchedule(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ScheduleRequest request) {
        UserProfileResponse schedule = scheduleService.updateSchedule(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.ok(schedule, "Schedule updated successfully"));
    }
}
