package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArtistRepository {

    Artist save(Artist artist);
    Optional<Artist> findById(UUID artistId);
    List<Artist> searchByName(String query);
    Page<Artist> findAll(Pageable pageable);
}