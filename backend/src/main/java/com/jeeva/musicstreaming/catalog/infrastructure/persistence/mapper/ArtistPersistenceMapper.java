package com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper;

import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.ArtistEntity;
import org.springframework.stereotype.Component;

@Component
public class ArtistPersistenceMapper {

    public ArtistEntity toEntity(Artist artist) {

        if (artist == null) {
            return null;
        }

        ArtistEntity entity = new ArtistEntity();

        entity.setArtistId(artist.getArtistId());
        entity.setName(artist.getName());
        entity.setRoles(artist.getRoles());

        return entity;
    }

    public Artist toDomain(ArtistEntity entity) {

        if (entity == null) {
            return null;
        }

        return new Artist(
                entity.getArtistId(),
                entity.getName(),
                entity.getRoles()
        );
    }
}