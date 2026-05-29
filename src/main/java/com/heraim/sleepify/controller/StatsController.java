package com.heraim.sleepify.controller;

import com.heraim.sleepify.dto.ApiResponse;
import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.dto.StatsSummaryResponse;
import com.heraim.sleepify.dto.StreakResponse;
import com.heraim.sleepify.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Stats", description = "Sleep statistics endpoints")
@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @Operation(summary = "Get aggregated stats for the current user")
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<StatsSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserDetails userDetails) {
        StatsSummaryResponse summary = statsService.getSummary(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }

    @Operation(summary = "Get current and longest sleep streak")
    @GetMapping("/streak")
    public ResponseEntity<ApiResponse<StreakResponse>> getStreak(
            @AuthenticationPrincipal UserDetails userDetails) {
        StreakResponse streak = statsService.getStreak(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(streak));
    }

    @Operation(summary = "Get last 7 days of session data")
    @GetMapping("/weekly")
    public ResponseEntity<ApiResponse<List<SleepSessionResponse>>> getWeekly(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<SleepSessionResponse> weekly = statsService.getWeekly(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(weekly));
    }
}
