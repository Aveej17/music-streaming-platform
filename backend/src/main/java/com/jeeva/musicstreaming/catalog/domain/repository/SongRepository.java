package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SongRepository {

    Song save(Song song);

    Optional<Song> findById(UUID songId);

    List<Song> searchPublishedByTitle(String query);

    Page<Song> findVisibleSongs(Pageable pageable);
    List<Song> findByAlbumId(UUID albumId);
    Optional<Song> findVisibleById(UUID songId);
}