package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;


import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.SongEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaSongRepository extends JpaRepository<SongEntity, UUID> {

    @Query("""
       SELECT s
       FROM SongEntity s
       JOIN AlbumEntity a
            ON s.albumId = a.albumId
       WHERE a.status = :status
         AND LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%'))
       """)
    List<SongEntity> searchPublishedSongs(
            AlbumStatus status,
            String query);

    @Query("""
    SELECT s
    FROM SongEntity s
    JOIN AlbumEntity a
        ON s.albumId = a.albumId
    WHERE a.status = 'PUBLISHED'
""")
    Page<SongEntity> findVisibleSongs(Pageable pageable);
}
