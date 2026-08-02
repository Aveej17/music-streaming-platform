package com.jeeva.musicstreaming.catalog.infrastructure.persistence.repository;

import com.jeeva.musicstreaming.catalog.domain.model.Artist;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.entity.ArtistEntity;
import com.jeeva.musicstreaming.catalog.infrastructure.persistence.mapper.ArtistPersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;



import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ArtistRepositoryImpl implements ArtistRepository {

    private final JpaArtistRepository jpaArtistRepository;
    private final ArtistPersistenceMapper mapper;

    @Override
    public Artist save(Artist artist) {

        log.debug("Persisting artist. artistId={}, name={}",
                artist.getArtistId(),
                artist.getName());

        ArtistEntity entity = mapper.toEntity(artist);

        ArtistEntity savedEntity = jpaArtistRepository.save(entity);

        log.info("Artist persisted successfully. artistId={}",
                savedEntity.getArtistId());

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Artist> findById(UUID artistId) {

        log.debug("Fetching artist. artistId={}", artistId);

        Optional<Artist> artist = jpaArtistRepository.findById(artistId)
                .map(mapper::toDomain);

        if (artist.isPresent()) {
            log.debug("Artist found. artistId={}", artistId);
        } else {
            log.debug("Artist not found. artistId={}", artistId);
        }

        return artist;
    }

    @Override
    public List<Artist> searchByName(String query) {

        log.debug("Searching artists. query={}", query);

        return jpaArtistRepository
                .findByNameContainingIgnoreCase(query)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Page<Artist> findAll(Pageable pageable) {

        log.debug("Fetching artists. page={}, size={}",
                pageable.getPageNumber(),
                pageable.getPageSize());

        return jpaArtistRepository
                .findAll(pageable)
                .map(mapper::toDomain);
    }

}