package com.jeeva.musicstreaming.catalog.application;

import com.jeeva.musicstreaming.cache.CacheKeyGenerator;
import com.jeeva.musicstreaming.cache.CacheService;
import com.jeeva.musicstreaming.cache.pubsub.CacheInvalidationEvent;
import com.jeeva.musicstreaming.cache.pubsub.CacheInvalidationPublisher;
import com.jeeva.musicstreaming.catalog.domain.model.Album;
import com.jeeva.musicstreaming.catalog.domain.repository.AlbumRepository;
import com.jeeva.musicstreaming.catalog.domain.repository.ArtistRepository;
import com.jeeva.musicstreaming.catalog.dto.CreateAlbumRequest;
import com.jeeva.musicstreaming.catalog.dto.CreateAlbumResponse;
import com.jeeva.musicstreaming.catalog.exception.AlbumNotFoundException;
import com.jeeva.musicstreaming.catalog.exception.ArtistNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    private final CacheService cacheService;
    private final CacheKeyGenerator cacheKeyGenerator;
    private final CacheInvalidationPublisher cacheInvalidationPublisher;

    @Transactional
    public CreateAlbumResponse createAlbum(CreateAlbumRequest request) {

        log.info(
                "Album creation requested. name={}",
                request.name()
        );

        request.artistIds().forEach(artistId ->
                artistRepository.findById(artistId)
                        .orElseThrow(() ->
                                new ArtistNotFoundException(artistId)));

        Album album = new Album(
                request.name(),
                request.artistIds()
        );

        Album savedAlbum = albumRepository.save(album);

        log.info(
                "Album created successfully. albumId={}",
                savedAlbum.getAlbumId()
        );

        return new CreateAlbumResponse(
                savedAlbum.getAlbumId(),
                savedAlbum.getName(),
                savedAlbum.getArtistIds(),
                savedAlbum.getStatus()
        );
    }

    @Transactional
    public void publishAlbum(UUID albumId) {

        log.info(
                "Publish album requested. albumId={}",
                albumId
        );

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() ->
                        new AlbumNotFoundException(albumId));

        album.publish();

        albumRepository.save(album);

        String cacheKey =
                cacheKeyGenerator.albumDetails(albumId);

        cacheService.evict(cacheKey);

        cacheInvalidationPublisher.publish(
                new CacheInvalidationEvent(cacheKey)
        );

        log.info(
                "Album published successfully. albumId={}",
                albumId
        );
    }
}
