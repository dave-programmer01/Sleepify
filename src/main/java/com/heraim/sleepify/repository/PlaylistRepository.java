package com.heraim.sleepify.repository;

import com.heraim.sleepify.entity.Playlist;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PlaylistRepository extends MongoRepository<Playlist, String> {
    List<Playlist> findByIsDefaultTrue();
}
