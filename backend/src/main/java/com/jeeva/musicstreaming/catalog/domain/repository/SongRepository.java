package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Song;

import java.util.Optional;
import java.util.UUID;

public interface SongRepository {

    Song save(Song song);

    Optional<Song> findById(UUID songId);

}