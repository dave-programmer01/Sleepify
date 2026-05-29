package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.PlaylistResponse;

import java.util.List;

/**
 * Service interface for playlist operations.
 */
public interface PlaylistService {

    /**
     * Returns all available lo-fi playlists.
     *
     * @return list of PlaylistResponse
     */
    List<PlaylistResponse> getAllPlaylists();

    /**
     * Returns a single playlist by ID.
     *
     * @param id the playlist ID
     * @return PlaylistResponse with track list
     */
    PlaylistResponse getPlaylist(String id);
}
