package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;


import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaSongRepository extends JpaRepository<SongEntity, UUID> {
}
