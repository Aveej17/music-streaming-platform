package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.domain.enums.AlbumStatus;
import com.jeeva.musicstreaming.catalog.domain.model.Album;
import com.jeeva.musicstreaming.catalog.domain.repository.AlbumRepository;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.AlbumEntity;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper.AlbumPersistenceMapper;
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
public class AlbumRepositoryImpl implements AlbumRepository {

    private final JpaAlbumRepository jpaAlbumRepository;
    private final AlbumPersistenceMapper mapper;

    @Override
    public Album save(Album album) {

        log.debug("Persisting album. albumId={}, name={}",
                album.getAlbumId(),
                album.getName());

        AlbumEntity entity = mapper.toEntity(album);

        AlbumEntity saved = jpaAlbumRepository.save(entity);

        log.info("Album persisted successfully. albumId={}",
                saved.getAlbumId());

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Album> findById(UUID albumId) {

        log.debug("Fetching album. albumId={}", albumId);

        return jpaAlbumRepository.findById(albumId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Album> searchPublishedByName(String query) {
        log.debug("Searching published albums. query={}", query);

        return jpaAlbumRepository
                .findByStatusAndNameContainingIgnoreCase(
                        AlbumStatus.PUBLISHED,
                        query
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Page<Album> findVisibleAlbums(Pageable pageable) {
        log.debug("Fetching published albums.");

        return jpaAlbumRepository.findByStatus(AlbumStatus.PUBLISHED, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public List<Album> findVisibleByArtistId(UUID artistId) {

        log.debug("Finding published albums for artistId={}", artistId);

        return jpaAlbumRepository
                .findByArtistIdsContainingAndStatus(
                        artistId,
                        AlbumStatus.PUBLISHED
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Album> findPublishedById(UUID albumId) {

        log.debug("Finding published album. albumId={}", albumId);

        return jpaAlbumRepository
                .findByAlbumIdAndStatus(
                        albumId,
                        AlbumStatus.PUBLISHED
                )
                .map(mapper::toDomain);
    }
}