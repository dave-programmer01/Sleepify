package com.heraim.sleepify.controller;

import com.heraim.sleepify.dto.ApiResponse;
import com.heraim.sleepify.dto.PlaylistResponse;
import com.heraim.sleepify.service.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Playlists", description = "Lo-fi playlist endpoints")
@RestController
@RequestMapping("/api/v1/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @Operation(summary = "List all available lo-fi playlists")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PlaylistResponse>>> getAllPlaylists() {
        List<PlaylistResponse> playlists = playlistService.getAllPlaylists();
        return ResponseEntity.ok(ApiResponse.ok(playlists));
    }

    @Operation(summary = "Get playlist details with track list")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistResponse>> getPlaylist(@PathVariable String id) {
        PlaylistResponse playlist = playlistService.getPlaylist(id);
        return ResponseEntity.ok(ApiResponse.ok(playlist));
    }
}
