package com.jeeva.musicstreaming.catalog.domain.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlbumRepository {
    Album save(Album album);
    Optional<Album> findById(UUID albumId);
    List<Album> searchPublishedByName(String query);
    Page<Album> findVisibleAlbums(Pageable pageable);
    List<Album> findVisibleByArtistId(UUID artistId);
    Optional<Album> findPublishedById(UUID albumId);
}
