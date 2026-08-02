package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.AlbumEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaAlbumRepository
        extends JpaRepository<AlbumEntity, UUID> {
}