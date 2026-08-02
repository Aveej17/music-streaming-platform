package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.domain.model.Song;
import com.jeeva.musicstreaming.catalog.domain.repository.SongRepository;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.SongEntity;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper.SongPersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SongRepositoryImpl implements SongRepository {

    private final JpaSongRepository jpaSongRepository;

    private final SongPersistenceMapper mapper;

    @Override
    public Song save(Song song) {

        log.debug("Persisting song. songId={}, title={}",
                song.getSongId(),
                song.getTitle());

        SongEntity entity = mapper.toEntity(song);

        SongEntity savedEntity = jpaSongRepository.save(entity);

        log.info("Song persisted successfully. songId={}",
                savedEntity.getSongId());

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Song> findById(UUID songId) {

        log.debug("Fetching song. songId={}", songId);

        Optional<Song> song = jpaSongRepository.findById(songId)
                .map(mapper::toDomain);

        if (song.isPresent()) {
            log.debug("Song found. songId={}", songId);
        } else {
            log.debug("Song not found. songId={}", songId);
        }

        return song;
    }

    @Override
    public List<Song> searchPublishedByTitle(String query) {

        log.debug("Searching published songs. query={}", query);

        return jpaSongRepository
                .searchPublishedSongs(
                        AlbumStatus.PUBLISHED,
                        query
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }


    @Override
    public Page<Song> findVisibleSongs(Pageable pageable) {

        log.debug("Fetching published songs.");

        return jpaSongRepository
                .findVisibleSongs(pageable)
                .map(mapper::toDomain);
    }

    @Override
    public List<Song> findByAlbumId(UUID albumId) {

        log.debug("Finding songs by albumId={}", albumId);

        return jpaSongRepository
                .findByAlbumId(albumId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Song> findVisibleById(UUID songId) {

        log.debug("Finding visible song. songId={}", songId);

        return jpaSongRepository
                .findVisibleById(songId)
                .map(mapper::toDomain);
    }
}