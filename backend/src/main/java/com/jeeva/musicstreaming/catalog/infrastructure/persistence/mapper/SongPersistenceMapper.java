package com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper;

import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.SongEntity;
import org.springframework.stereotype.Component;

@Component
public class SongPersistenceMapper {

    public SongEntity toEntity(Song song) {

        if (song == null) {
            return null;
        }

        SongEntity entity = new SongEntity();

        entity.setSongId(song.getSongId());
        entity.setTitle(song.getTitle());
        entity.setDurationInSeconds(song.getDurationInSeconds());
        entity.setAudioUrl(song.getAudioUrl());
        entity.setAlbumId(song.getAlbumId());
        entity.setArtistIds(song.getArtistIds());

        return entity;
    }

    public Song toDomain(SongEntity entity) {

        if (entity == null) {
            return null;
        }

        return new Song(
                entity.getSongId(),
                entity.getTitle(),
                entity.getDurationInSeconds(),
                entity.getAudioUrl(),
                entity.getAlbumId(),
                entity.getArtistIds()
        );
    }
}