package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.AlbumEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaAlbumRepository
        extends JpaRepository<AlbumEntity, UUID> {

    List<AlbumEntity> findByStatusAndNameContainingIgnoreCase(
            AlbumStatus status,
            String query
    );

    Page<AlbumEntity> findByStatus(
            AlbumStatus status,
            Pageable pageable
    );

    List<AlbumEntity> findByArtistIdsContainingAndStatus(
            UUID artistId,
            AlbumStatus status
    );

    Optional<AlbumEntity> findByAlbumIdAndStatus(
            UUID albumId,
            AlbumStatus status
    );

}