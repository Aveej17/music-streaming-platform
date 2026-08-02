package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.ArtistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaArtistRepository extends JpaRepository<ArtistEntity, UUID> {
    List<ArtistEntity> findByNameContainingIgnoreCase(String name);
}