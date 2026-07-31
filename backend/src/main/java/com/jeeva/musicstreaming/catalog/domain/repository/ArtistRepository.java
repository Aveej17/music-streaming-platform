package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Artist;

import java.util.Optional;
import java.util.UUID;

public interface ArtistRepository {

    Artist save(Artist artist);
    Optional<Artist> findById(UUID artistId);
}