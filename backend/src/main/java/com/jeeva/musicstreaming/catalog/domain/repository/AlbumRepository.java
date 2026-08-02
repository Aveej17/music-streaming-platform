package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Album;

import java.util.Optional;
import java.util.UUID;

public interface AlbumRepository {
    Album save(Album album);
    Optional<Album> findById(UUID albumId);
}
