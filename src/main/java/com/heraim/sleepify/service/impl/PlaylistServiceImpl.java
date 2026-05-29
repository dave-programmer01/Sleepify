package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.PlaylistResponse;
import com.heraim.sleepify.dto.TrackResponse;
import com.heraim.sleepify.entity.Playlist;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.PlaylistRepository;
import com.heraim.sleepify.service.PlaylistService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of PlaylistService for retrieving lo-fi playlists.
 */
@Service
public class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    /**
     * Returns all available lo-fi playlists.
     *
     * @return list of PlaylistResponse
     */
    @Override
    public List<PlaylistResponse> getAllPlaylists() {
        return playlistRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns a single playlist by ID.
     *
     * @param id the playlist ID
     * @return PlaylistResponse with track list
     */
    @Override
    public PlaylistResponse getPlaylist(String id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found: " + id));
        return toResponse(playlist);
    }

    private PlaylistResponse toResponse(Playlist p) {
        List<TrackResponse> tracks = p.getTracks() == null ? List.of() :
                p.getTracks().stream()
                        .map(t -> new TrackResponse(t.getTitle(), t.getArtist(), t.getAudioUrl(), t.getDurationSeconds()))
                        .collect(Collectors.toList());
        return new PlaylistResponse(p.getId(), p.getName(), p.getDescription(),
                p.getCoverImageUrl(), tracks, p.isDefault());
    }
}
