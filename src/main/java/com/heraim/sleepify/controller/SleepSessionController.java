package com.heraim.sleepify.controller;

import com.heraim.sleepify.dto.ApiResponse;
import com.heraim.sleepify.dto.LogSessionRequest;
import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.service.SleepSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Sessions", description = "Sleep session endpoints")
@RestController
@RequestMapping("/api/v1/sessions")
public class SleepSessionController {

    private final SleepSessionService sleepSessionService;

    public SleepSessionController(SleepSessionService sleepSessionService) {
        this.sleepSessionService = sleepSessionService;
    }

    @Operation(summary = "Log a completed sleep session")
    @PostMapping
    public ResponseEntity<ApiResponse<SleepSessionResponse>> logSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody LogSessionRequest request) {
        SleepSessionResponse session = sleepSessionService.logSession(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(session, "Session logged successfully"));
    }

    @Operation(summary = "Get paginated list of past sessions")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SleepSessionResponse>>> getSessions(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<SleepSessionResponse> sessions = sleepSessionService.getSessions(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(sessions));
    }

    @Operation(summary = "Get a single session by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SleepSessionResponse>> getSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        SleepSessionResponse session = sleepSessionService.getSession(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.ok(session));
    }

    @Operation(summary = "Delete a session by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        sleepSessionService.deleteSession(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Session deleted successfully"));
    }
}
