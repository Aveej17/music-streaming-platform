package com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper;

import com.jeeva.musicstreaming.catalog.domain.model.Album;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.AlbumEntity;
import org.springframework.stereotype.Component;

@Component
public class AlbumPersistenceMapper {

    public AlbumEntity toEntity(Album album) {

        if (album == null) {
            return null;
        }

        AlbumEntity entity = new AlbumEntity();

        entity.setAlbumId(album.getAlbumId());
        entity.setName(album.getName());
        entity.setArtistIds(album.getArtistIds());
        entity.setSongIds(album.getSongIds());
        entity.setStatus(album.getStatus());

        return entity;
    }

    public Album toDomain(AlbumEntity entity) {

        if (entity == null) {
            return null;
        }

        return new Album(
                entity.getAlbumId(),
                entity.getName(),
                entity.getSongIds(),
                entity.getArtistIds(),
                entity.getStatus()
        );
    }
}